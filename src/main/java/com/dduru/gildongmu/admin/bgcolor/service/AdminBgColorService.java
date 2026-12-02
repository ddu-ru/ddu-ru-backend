package com.dduru.gildongmu.admin.bgcolor.service;

import com.dduru.gildongmu.admin.audit.service.AdminAuditService;
import com.dduru.gildongmu.admin.bgcolor.dto.AdminBgColorReorderRequest;
import com.dduru.gildongmu.admin.bgcolor.dto.AdminBgColorResponse;
import com.dduru.gildongmu.admin.bgcolor.dto.AdminBgColorUpdateRequest;
import com.dduru.gildongmu.profile.domain.BgColor;
import com.dduru.gildongmu.profile.exception.BgColorNotFoundException;
import com.dduru.gildongmu.profile.exception.DuplicateBgColorException;
import com.dduru.gildongmu.profile.exception.InvalidBgColorException;
import com.dduru.gildongmu.profile.exception.InvalidBgColorOrderException;
import com.dduru.gildongmu.profile.repository.BgColorRepository;
import com.dduru.gildongmu.profile.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminBgColorService {

    private static final Pattern ARGB_PATTERN = Pattern.compile("^0x[0-9A-Fa-f]{8}$");

    private final BgColorRepository repository;
    private final ProfileRepository profileRepository;
    private final AdminAuditService auditService;

    public List<AdminBgColorResponse> findAll() {
        return repository.findAllByOrderByDisplayOrderAsc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public AdminBgColorResponse update(Long id, Long adminUserId, AdminBgColorUpdateRequest request) {
        List<BgColor> colors = repository.findAllForUpdate();
        BgColor target = colors.stream().filter(color -> color.getId().equals(id)).findFirst()
                .orElseThrow(BgColorNotFoundException::new);
        List<AdminBgColorResponse> before = colors.stream().map(this::toResponse).toList();

        if (request.hexCode() != null) {
            String normalized = normalizeHex(request.hexCode());
            if (repository.existsByHexCodeIgnoreCaseAndIdNot(normalized, id)) {
                throw new DuplicateBgColorException();
            }
            target.updateHexCode(normalized);
        }
        if (request.displayOrder() != null && !request.displayOrder().equals(target.getDisplayOrder())) {
            BgColor occupant = colors.stream()
                    .filter(color -> color.getDisplayOrder().equals(request.displayOrder()))
                    .findFirst()
                    .orElseThrow(InvalidBgColorOrderException::new);
            int previousOrder = target.getDisplayOrder();
            target.updateDisplayOrder(request.displayOrder());
            occupant.updateDisplayOrder(previousOrder);
        }

        flushDuplicateAsBusinessError();
        List<AdminBgColorResponse> after = colors.stream().map(this::toResponse).toList();
        auditService.record(adminUserId, "UPDATE", "BG_COLOR", id, before, after);
        return toResponse(target);
    }

    @Transactional
    public List<AdminBgColorResponse> reorder(Long adminUserId, AdminBgColorReorderRequest request) {
        List<BgColor> colors = repository.findAllForUpdate();
        validateCompleteOrder(colors, request.bgColorIds());
        List<AdminBgColorResponse> before = colors.stream().map(this::toResponse).toList();
        Map<Long, BgColor> byId = new HashMap<>();
        colors.forEach(color -> byId.put(color.getId(), color));
        for (int index = 0; index < request.bgColorIds().size(); index++) {
            byId.get(request.bgColorIds().get(index)).updateDisplayOrder(index + 1);
        }
        List<AdminBgColorResponse> after = request.bgColorIds().stream()
                .map(byId::get).map(this::toResponse).toList();
        auditService.record(adminUserId, "REORDER", "BG_COLOR", null, before, after);
        return after;
    }

    private AdminBgColorResponse toResponse(BgColor color) {
        return AdminBgColorResponse.of(color, profileRepository.countByBgColor_Id(color.getId()));
    }

    private String normalizeHex(String value) {
        String stripped = value.strip();
        if (!ARGB_PATTERN.matcher(stripped).matches()) {
            throw new InvalidBgColorException();
        }
        return "0x" + stripped.substring(2).toUpperCase(Locale.ROOT);
    }

    private void validateCompleteOrder(List<BgColor> colors, List<Long> requestedIds) {
        if (requestedIds.size() != colors.size()
                || new HashSet<>(requestedIds).size() != requestedIds.size()
                || !colors.stream().map(BgColor::getId).collect(java.util.stream.Collectors.toSet())
                .equals(new HashSet<>(requestedIds))) {
            throw new InvalidBgColorOrderException();
        }
    }

    private void flushDuplicateAsBusinessError() {
        try {
            repository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateBgColorException();
        }
    }
}
