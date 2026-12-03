package targets.services.query;

import com.netpilot.api.common.error.NotFoundException;
import com.netpilot.api.targets.constants.TargetConstants;
import com.netpilot.api.targets.dtos.TargetResponse;
import com.netpilot.api.targets.exceptions.TargetNotFoundException;
import com.netpilot.api.targets.model.TargetType;
import com.netpilot.api.targets.model.Targets;
import com.netpilot.api.targets.repository.TargetRepository;
import com.netpilot.api.targets.service.query.impl.TargetQueryServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;


import java.lang.reflect.Field;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TargetQueryServiceImplTest {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC);

    @Mock
    private TargetRepository targetRepository;

    @InjectMocks
    private TargetQueryServiceImpl targetQueryService;

    private static final Targets target1 =
            Targets.builder().id(1L).slug("web-01").name("Web server").type(TargetType.DEVICE).type(TargetType.DEVICE)
                    .createdAt(LocalDateTime.now(FIXED_CLOCK)).build();
    private static final Targets target2 =
            Targets.builder().id(2L).slug("Slug2").name("Name2").type(TargetType.CONTAINER).build();
    private static final Targets target3 =
            Targets.builder().id(3L).slug("Slug3").name("Name3").type(TargetType.CONTAINER).build();


    @Test
    void listTargets_returnsList() {
        Pageable pageable = PageRequest.of(0, 10);

        when(targetRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(target1), pageable, 1L));

        Page<TargetResponse> result = targetQueryService.listTargets(pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        TargetResponse response = result.getContent().get(0);
        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.slug()).isEqualTo("web-01");
        assertThat(response.name()).isEqualTo("Web server");
        assertThat(response.type()).isEqualTo(TargetType.DEVICE);
        assertThat(response.createdAt()).isEqualTo(LocalDateTime.now(FIXED_CLOCK));
        verify(targetRepository).findAll(pageable);
    }

    @Test
    void getTarget_ThrowsWhenNotFound() {
        Long missingId = 9L;

        when(targetRepository.findById(missingId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> targetQueryService.getTarget(missingId))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Target " + missingId + " not found");
    }

    @Test
    void getTarget_ReturnsTarget(){
        when(targetRepository.findById(target1.getId())).thenReturn(Optional.of(target1));

        TargetResponse response = targetQueryService.getTarget(target1.getId());

        assertThat(targetQueryService.getTarget(target1.getId())).isEqualTo(response);
    }

}
