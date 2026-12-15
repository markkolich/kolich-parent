package foobar;

import org.assertj.core.api.Assertions; // violation
import org.hamcrest.Matchers; // violation
import org.junit.jupiter.api.DisplayName; // violation
import org.junit.jupiter.api.Nested; // violation
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks; // violation
import org.mockito.Mock; // violation
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension; // violation

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.hamcrest.MatcherAssert.assertThat; // violation

public final class InputTestFrameworks {

}
