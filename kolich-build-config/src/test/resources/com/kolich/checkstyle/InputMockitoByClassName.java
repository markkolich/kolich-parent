package foobar;

import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any; // violation
import static org.mockito.Mockito.mock; // violation
import static org.mockito.Mockito.when; // violation

public final class InputMockitoByClassName {

}
