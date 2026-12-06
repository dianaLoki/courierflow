package com.courierflow.unit;
import com.courierflow.domain.*;
import com.courierflow.dto.ApiModels.*;
import com.courierflow.entity.*;
import com.courierflow.repository.*;
import com.courierflow.service.*;
import com.courierflow.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
/** Проверяет нормализацию email, хеширование и ограничения пароля. */
class UserServiceTest {
    private final UserAccountRepository users=mock(UserAccountRepository.class);
    private final CourierProfileRepository couriers=mock(CourierProfileRepository.class);
    private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder(4);
    private final UserService service=new UserService(users,couriers,encoder,mock(WorkflowLock.class));
    @Test void createsCourier(){when(users.findByEmail("test@example.org")).thenReturn(Optional.empty());when(users.save(any())).thenAnswer(i->{var u=i.getArgument(0,UserAccount.class);ReflectionTestUtils.setField(u,"id",7L);assertTrue(encoder.matches("Secret123",u.getPasswordHash()));return u;});var result=service.create(new Registration("Test@example.org","Secret123","Курьер","123"),Role.COURIER);assertEquals("test@example.org",result.email());verify(couriers).save(argThat(c->c.getUserId().equals(7L)&&c.getStatus()==CourierStatus.OFFLINE));}
    @Test void duplicate(){when(users.findByEmail("a@example.org")).thenReturn(Optional.of(new UserAccount()));assertThrows(ApiException.class,()->service.create(new Registration("a@example.org","Secret123","A","123"),Role.CLIENT));}
    @Test void longUtf8Password(){when(users.findByEmail("a@example.org")).thenReturn(Optional.empty());assertThrows(ApiException.class,()->service.create(new Registration("a@example.org","я".repeat(40),"A","123"),Role.CLIENT));}
    @Test void disabledSession(){var u=new UserAccount();u.setEnabled(false);when(users.findByEmail("a")).thenReturn(Optional.of(u));assertThrows(ApiException.class,()->service.current("a"));}
    @Test void passwordChange(){var u=new UserAccount();u.setEnabled(true);u.setPasswordHash(encoder.encode("Old12345"));when(users.findByEmail("a")).thenReturn(Optional.of(u));assertThrows(ApiException.class,()->service.password("a",new PasswordInput("bad","New12345")));service.password("a",new PasswordInput("Old12345","New12345"));assertTrue(encoder.matches("New12345",u.getPasswordHash()));}
    /** Сервис не допускает короткий пароль даже при вызове вне REST-контроллера. */
    @Test void shortPassword(){when(users.findByEmail("a@example.org")).thenReturn(Optional.empty());assertThrows(ApiException.class,()->service.create(new Registration("a@example.org","123","A","123"),Role.CLIENT));verify(users,never()).save(any());}
}
