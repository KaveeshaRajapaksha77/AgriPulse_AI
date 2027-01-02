package com.agripulse.telemetry.service;

import com.agripulse.telemetry.entity.SensorReading;
import com.agripulse.telemetry.exception.ResourceNotFoundException;
import com.agripulse.telemetry.repository.SensorReadingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SensorReadingServiceTest {

    @Mock
    private SensorReadingRepository sensorReadingRepository;

    @InjectMocks
    private SensorReadingService sensorReadingService;

    private SensorReading createSampleReading(Long id, Long equipmentId, LocalDateTime recordedAt) {
        SensorReading reading = new SensorReading();
        reading.setId(id);
        reading.setEquipmentId(equipmentId);
        reading.setTemperature(new BigDecimal("68.50"));
        reading.setVibration(new BigDecimal("2.35"));
        reading.setPressure(new BigDecimal("310.75"));
        reading.setMotorCurrent(new BigDecimal("14.20"));
        reading.setWaterFlow(new BigDecimal("125.40"));
        reading.setRecordedAt(recordedAt);
        reading.setCreatedAt(recordedAt);
        return reading;
    }

    @Test
    void createReading_shouldSaveAndReturnReading() {
        LocalDateTime now = LocalDateTime.of(2027, 1, 2, 10, 0);
        SensorReading input = createSampleReading(null, 101L, now);
        SensorReading saved = createSampleReading(1L, 101L, now);

        when(sensorReadingRepository.save(input)).thenReturn(saved);

        SensorReading result = sensorReadingService.createReading(input);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEquipmentId()).isEqualTo(101L);
        verify(sensorReadingRepository).save(input);
    }

    @Test
    void getAllReadings_shouldReturnAllReadings() {
        LocalDateTime t1 = LocalDateTime.of(2027, 1, 2, 9, 0);
        LocalDateTime t2 = LocalDateTime.of(2027, 1, 2, 10, 0);
        List<SensorReading> readings = List.of(
                createSampleReading(1L, 101L, t1),
                createSampleReading(2L, 102L, t2));

        when(sensorReadingRepository.findAll()).thenReturn(readings);

        List<SensorReading> result = sensorReadingService.getAllReadings();

        assertThat(result).hasSize(2).containsExactlyElementsOf(readings);
        verify(sensorReadingRepository).findAll();
    }

    @Test
    void getReadingById_whenFound_shouldReturnReading() {
        LocalDateTime now = LocalDateTime.of(2027, 1, 2, 10, 0);
        SensorReading reading = createSampleReading(1L, 101L, now);

        when(sensorReadingRepository.findById(1L)).thenReturn(Optional.of(reading));

        SensorReading result = sensorReadingService.getReadingById(1L);

        assertThat(result).isEqualTo(reading);
        verify(sensorReadingRepository).findById(1L);
    }

    @Test
    void getReadingById_whenNotFound_shouldThrowResourceNotFoundException() {
        when(sensorReadingRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sensorReadingService.getReadingById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(sensorReadingRepository).findById(99L);
    }

    @Test
    void getReadingsByEquipmentId_shouldReturnReadingsList() {
        LocalDateTime t1 = LocalDateTime.of(2027, 1, 2, 9, 0);
        LocalDateTime t2 = LocalDateTime.of(2027, 1, 2, 9, 30);
        List<SensorReading> readings = List.of(
                createSampleReading(1L, 101L, t1),
                createSampleReading(2L, 101L, t2));

        when(sensorReadingRepository.findByEquipmentId(101L)).thenReturn(readings);

        List<SensorReading> result = sensorReadingService.getReadingsByEquipmentId(101L);

        assertThat(result).hasSize(2).containsExactlyElementsOf(readings);
        verify(sensorReadingRepository).findByEquipmentId(101L);
    }

    @Test
    void getReadingsByEquipmentIdWithPageable_shouldReturnPage() {
        LocalDateTime now = LocalDateTime.of(2027, 1, 2, 10, 0);
        Pageable pageable = PageRequest.of(0, 10);
        List<SensorReading> content = List.of(createSampleReading(1L, 101L, now));
        Page<SensorReading> page = new PageImpl<>(content, pageable, 1);

        when(sensorReadingRepository.findByEquipmentId(101L, pageable)).thenReturn(page);

        Page<SensorReading> result = sensorReadingService.getReadingsByEquipmentId(101L, pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).containsExactlyElementsOf(content);
        verify(sensorReadingRepository).findByEquipmentId(101L, pageable);
    }

    @Test
    void getLatestReadingByEquipmentId_whenFound_shouldReturnLatestReading() {
        LocalDateTime latestTime = LocalDateTime.of(2027, 1, 2, 12, 0);
        SensorReading latest = createSampleReading(5L, 101L, latestTime);

        when(sensorReadingRepository.findTopByEquipmentIdOrderByRecordedAtDesc(101L))
                .thenReturn(Optional.of(latest));

        SensorReading result = sensorReadingService.getLatestReadingByEquipmentId(101L);

        assertThat(result).isEqualTo(latest);
        verify(sensorReadingRepository).findTopByEquipmentIdOrderByRecordedAtDesc(101L);
    }

    @Test
    void getLatestReadingByEquipmentId_whenNotFound_shouldThrowResourceNotFoundException() {
        when(sensorReadingRepository.findTopByEquipmentIdOrderByRecordedAtDesc(999L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> sensorReadingService.getLatestReadingByEquipmentId(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");

        verify(sensorReadingRepository).findTopByEquipmentIdOrderByRecordedAtDesc(999L);
    }

    @Test
    void getReadingsByEquipmentIdAndDateRange_whenValidRange_shouldReturnReadings() {
        LocalDateTime start = LocalDateTime.of(2027, 1, 2, 8, 0);
        LocalDateTime end = LocalDateTime.of(2027, 1, 2, 12, 0);
        List<SensorReading> readings = List.of(
                createSampleReading(1L, 101L, LocalDateTime.of(2027, 1, 2, 9, 0)),
                createSampleReading(2L, 101L, LocalDateTime.of(2027, 1, 2, 11, 0)));

        when(sensorReadingRepository.findByEquipmentIdAndRecordedAtBetween(101L, start, end))
                .thenReturn(readings);

        List<SensorReading> result = sensorReadingService.getReadingsByEquipmentIdAndDateRange(101L, start, end);

        assertThat(result).hasSize(2).containsExactlyElementsOf(readings);
        verify(sensorReadingRepository).findByEquipmentIdAndRecordedAtBetween(101L, start, end);
    }

    @Test
    void getReadingsByEquipmentIdAndDateRange_whenStartIsNull_shouldThrowIllegalArgumentException() {
        LocalDateTime end = LocalDateTime.of(2027, 1, 2, 12, 0);

        assertThatThrownBy(() -> sensorReadingService.getReadingsByEquipmentIdAndDateRange(101L, null, end))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be null");

        verify(sensorReadingRepository, never())
                .findByEquipmentIdAndRecordedAtBetween(101L, null, end);
    }

    @Test
    void getReadingsByEquipmentIdAndDateRange_whenEndIsNull_shouldThrowIllegalArgumentException() {
        LocalDateTime start = LocalDateTime.of(2027, 1, 2, 8, 0);

        assertThatThrownBy(() -> sensorReadingService.getReadingsByEquipmentIdAndDateRange(101L, start, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be null");

        verify(sensorReadingRepository, never())
                .findByEquipmentIdAndRecordedAtBetween(101L, start, null);
    }

    @Test
    void getReadingsByEquipmentIdAndDateRange_whenStartIsAfterEnd_shouldThrowIllegalArgumentException() {
        LocalDateTime start = LocalDateTime.of(2027, 1, 2, 14, 0);
        LocalDateTime end = LocalDateTime.of(2027, 1, 2, 10, 0);

        assertThatThrownBy(() -> sensorReadingService.getReadingsByEquipmentIdAndDateRange(101L, start, end))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be after");

        verify(sensorReadingRepository, never())
                .findByEquipmentIdAndRecordedAtBetween(101L, start, end);
    }

    @Test
    void deleteReading_whenFound_shouldDeleteReading() {
        LocalDateTime now = LocalDateTime.of(2027, 1, 2, 10, 0);
        SensorReading reading = createSampleReading(1L, 101L, now);

        when(sensorReadingRepository.findById(1L)).thenReturn(Optional.of(reading));

        sensorReadingService.deleteReading(1L);

        verify(sensorReadingRepository).findById(1L);
        verify(sensorReadingRepository).delete(reading);
    }

    @Test
    void deleteReading_whenNotFound_shouldThrowResourceNotFoundException() {
        when(sensorReadingRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sensorReadingService.deleteReading(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(sensorReadingRepository).findById(99L);
        verify(sensorReadingRepository, never()).delete(org.mockito.ArgumentMatchers.any());
    }
}
