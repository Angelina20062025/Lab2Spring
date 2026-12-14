package ru.kafpin.lab2;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import ru.kafpin.lab2.repository.EnrolleeRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrolleeServiceTest {

    @Mock
    private EnrolleeRepository enrolleeRepository;

    @InjectMocks
    private EnrolleeService enrolleeService;

    private Enrollee enrollee;
    private EnrolleeDTO enrolleeDTO;

    @BeforeEach
    void setUp() {
        Address address = new Address();
        address.setZipCode("602267");
        address.setCountry("Россия");
        address.setCity("Муром");
        address.setStreet("Ленина");
        address.setHouse("10");
        address.setApartment("5");

        enrollee = new Enrollee();
        enrollee.setId(1L);
        enrollee.setLastName("Иванов");
        enrollee.setFirstName("Иван");
        enrollee.setMiddleName("Иванович");
        enrollee.setGender("Мужской");
        enrollee.setNationality("Россия");
        enrollee.setBirthDate(LocalDate.of(2005, 5, 15));
        enrollee.setPassingScore(250);
        enrollee.setAddress(address);

        enrolleeDTO = new EnrolleeDTO(enrollee);
    }

    @Test
    @DisplayName("Позитивный: получение существующего абитуриента по id")
    void getEnrolleeById_shouldReturnEnrolleeDTO() {
        when(enrolleeRepository.findById(1L)).thenReturn(Optional.of(enrollee));

        EnrolleeDTO result = enrolleeService.getEnrolleeById(1L);

        assertNotNull(result);
        assertAll(
                () -> assertEquals(enrollee.getId(), result.getId()),
                () -> assertEquals(enrollee.getLastName(), result.getLastName()),
                () -> assertEquals(enrollee.getFirstName(), result.getFirstName()),
                () -> assertEquals(enrollee.getAddress().getCity(), result.getCity()),
                () -> assertEquals(enrollee.getPassingScore(), result.getPassingScore())
        );
    }

    @Test
    @DisplayName("Негативный: выброс исключения, если абитуриент не найден")
    void getEnrolleeById_shouldThrowWhenNotFound() {
        when(enrolleeRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enrolleeService.getEnrolleeById(99L)
        );
        assertTrue(exception.getMessage().contains("99"));
    }

    @Test
    @DisplayName("Позитивный: получение списка абитуриентов по городу")
    void getEnrolleesByCity_shouldReturnList() {

        String targetCity = enrollee.getAddress().getCity();
        when(enrolleeRepository.findByAddressCity(targetCity)).thenReturn(List.of(enrollee));

        List<EnrolleeDTO> result = enrolleeService.getEnrolleesByCity(targetCity);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertAll(
                () -> assertEquals(enrollee.getLastName(), result.get(0).getLastName()),
                () -> assertEquals(targetCity, result.get(0).getCity())
        );
    }

    @Test
    @DisplayName("Негативный: выброс исключения при пустом названии города")
    void getEnrolleesByCity_shouldThrowWhenCityIsEmpty() {
        assertThrows(
                IllegalArgumentException.class,
                () -> enrolleeService.getEnrolleesByCity("   ")
        );
        verifyNoInteractions(enrolleeRepository);
    }

    @Test
    @DisplayName("Позитивный: сохранение абитуриента и проверка корректности переданных данных")
    void createEnrollee_shouldSaveWithCorrectData() {
        when(enrolleeRepository.save(any(Enrollee.class))).thenReturn(enrollee);

        EnrolleeDTO result = enrolleeService.createEnrollee(enrolleeDTO);

        assertNotNull(result);
        verify(enrolleeRepository, times(1)).save(argThat(savedEntity ->
                enrolleeDTO.getLastName().equals(savedEntity.getLastName()) &&
                        enrolleeDTO.getFirstName().equals(savedEntity.getFirstName()) &&
                        savedEntity.getPassingScore() == enrolleeDTO.getPassingScore() &&
                        savedEntity.getAddress() != null &&
                        enrolleeDTO.getCity().equals(savedEntity.getAddress().getCity())
        ));
    }

    @Test
    @DisplayName("Негативный: ошибка при некорректном балле")
    void createEnrollee_shouldNotSaveWhenScoreInvalid() {
        enrolleeDTO.setPassingScore(450);

        assertThrows(
                IllegalArgumentException.class,
                () -> enrolleeService.createEnrollee(enrolleeDTO)
        );
        verify(enrolleeRepository, never()).save(any(Enrollee.class));
    }

    @Test
    @DisplayName("Позитивный: удаление существующего абитуриента по id")
    void deleteEnrollee_shouldCallDeleteById() {
        Long targetId = enrollee.getId();
        when(enrolleeRepository.findById(targetId)).thenReturn(Optional.of(enrollee));
        enrolleeService.deleteEnrollee(targetId);
        verify(enrolleeRepository, times(1)).deleteById(targetId);
    }

    @Test
    @DisplayName("Негативный: отмена удаления, если абитуриент не найден")
    void deleteEnrollee_shouldNotDeleteWhenNotFound() {
        Long missingId = 99L;
        when(enrolleeRepository.findById(missingId)).thenReturn(Optional.empty());
        assertThrows(
                ResponseStatusException.class,
                () -> enrolleeService.deleteEnrollee(missingId)
        );
        verify(enrolleeRepository, never()).deleteById(anyLong());
    }
}