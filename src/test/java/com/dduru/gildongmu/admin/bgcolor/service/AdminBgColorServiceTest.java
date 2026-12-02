package com.dduru.gildongmu.admin.bgcolor.service;

import com.dduru.gildongmu.admin.audit.service.AdminAuditService;
import com.dduru.gildongmu.admin.bgcolor.dto.AdminBgColorReorderRequest;
import com.dduru.gildongmu.admin.bgcolor.dto.AdminBgColorUpdateRequest;
import com.dduru.gildongmu.profile.domain.BgColor;
import com.dduru.gildongmu.profile.exception.DuplicateBgColorException;
import com.dduru.gildongmu.profile.exception.InvalidBgColorException;
import com.dduru.gildongmu.profile.exception.InvalidBgColorOrderException;
import com.dduru.gildongmu.profile.repository.BgColorRepository;
import com.dduru.gildongmu.profile.repository.ProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminBgColorServiceTest {

    @Mock BgColorRepository repository;
    @Mock ProfileRepository profileRepository;
    @Mock AdminAuditService auditService;
    @InjectMocks AdminBgColorService service;

    private BgColor first;
    private BgColor second;

    @BeforeEach
    void setUp() {
        first = color(1L, "0xFFF4B3BE", 1);
        second = color(2L, "0xFFFCE29F", 2);
    }

    @Test
    void update_normalizesHexAndSwapsOrder() {
        when(repository.findAllForUpdate()).thenReturn(List.of(first, second));
        when(repository.existsByHexCodeIgnoreCaseAndIdNot("0xFFAABBCC", 1L)).thenReturn(false);

        var result = service.update(1L, 9L, new AdminBgColorUpdateRequest("0xffaabbcc", 2));

        assertThat(result.hexCode()).isEqualTo("0xFFAABBCC");
        assertThat(first.getDisplayOrder()).isEqualTo(2);
        assertThat(second.getDisplayOrder()).isEqualTo(1);
        verify(repository).flush();
        verify(auditService).record(org.mockito.ArgumentMatchers.eq(9L), org.mockito.ArgumentMatchers.eq("UPDATE"),
                org.mockito.ArgumentMatchers.eq("BG_COLOR"), org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void update_rejectsInvalidOrDuplicateHex() {
        when(repository.findAllForUpdate()).thenReturn(List.of(first, second));
        assertThatThrownBy(() -> service.update(1L, 9L, new AdminBgColorUpdateRequest("#AABBCC", null)))
                .isInstanceOf(InvalidBgColorException.class);

        when(repository.existsByHexCodeIgnoreCaseAndIdNot("0xFFAABBCC", 1L)).thenReturn(true);
        assertThatThrownBy(() -> service.update(1L, 9L, new AdminBgColorUpdateRequest("0xFFAABBCC", null)))
                .isInstanceOf(DuplicateBgColorException.class);
    }

    @Test
    void reorder_requiresEveryIdExactlyOnce() {
        when(repository.findAllForUpdate()).thenReturn(List.of(first, second));

        assertThatThrownBy(() -> service.reorder(9L, new AdminBgColorReorderRequest(List.of(1L, 1L))))
                .isInstanceOf(InvalidBgColorOrderException.class);

        var result = service.reorder(9L, new AdminBgColorReorderRequest(List.of(2L, 1L)));
        assertThat(result).extracting(value -> value.id()).containsExactly(2L, 1L);
        assertThat(second.getDisplayOrder()).isEqualTo(1);
        assertThat(first.getDisplayOrder()).isEqualTo(2);
    }

    private BgColor color(Long id, String hex, int order) {
        BgColor color = BgColor.builder().hexCode(hex).displayOrder(order).build();
        ReflectionTestUtils.setField(color, "id", id);
        return color;
    }
}
