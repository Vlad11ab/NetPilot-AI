package targets.services.command;

import com.netpilot.api.common.error.BadRequestException;
import com.netpilot.api.common.error.ConflictException;
import com.netpilot.api.targets.dtos.TargetCreateRequest;
import com.netpilot.api.targets.dtos.TargetResponse;
import com.netpilot.api.targets.model.TargetType;
import com.netpilot.api.targets.model.Targets;
import com.netpilot.api.targets.repository.TargetRepository;
import com.netpilot.api.targets.service.command.impl.TargetCommandServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TargetCommandServiceImplTest {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC);

    @Mock
    private TargetRepository targetRepository;

    private TargetCommandServiceImpl targetCommandService;

    @BeforeEach
    void setUp() {
        targetCommandService = new TargetCommandServiceImpl(targetRepository, FIXED_CLOCK);
    }

    @Test
    void create_validRequest_savesAndReturnsResponse() {
        TargetCreateRequest request = new TargetCreateRequest("slug","name",TargetType.CONTAINER);
        LocalDateTime expectedCreatedAt = LocalDateTime.now(FIXED_CLOCK);

        Targets saved = Targets.builder()
                .id(1L)
                .slug("slug")
                .name("name")
                .type(TargetType.CONTAINER)
                .createdAt(expectedCreatedAt)
                .build();

        when(targetRepository.existsBySlug("slug")).thenReturn(false);
        when(targetRepository.save(any(Targets.class))).thenReturn(saved);

        TargetResponse response = targetCommandService.createTarget(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.slug()).isEqualTo("slug");
        assertThat(response.name()).isEqualTo("name");
        assertThat(response.type()).isEqualTo(TargetType.CONTAINER);
        assertThat(response.createdAt()).isEqualTo(expectedCreatedAt);
        verify(targetRepository).save(any(Targets.class));
    }


    @Test
    void create_deviceType_throwsBadRequest() {
        TargetCreateRequest request = new TargetCreateRequest("slug", "device", TargetType.DEVICE);

        assertThatThrownBy(() -> targetCommandService.createTarget(request))
                .isInstanceOf(BadRequestException.class);

        verifyNoInteractions(targetRepository);
    }

    @Test
    void create_existingSlug_throwsConflict() {
        TargetCreateRequest request = new TargetCreateRequest("slug", "name", TargetType.CONTAINER);
        when(targetRepository.existsBySlug("slug")).thenReturn(true);

        assertThatThrownBy(() -> targetCommandService.createTarget(request))
                .isInstanceOf(ConflictException.class);

        verify(targetRepository, never()).save(any(Targets.class));
    }
}