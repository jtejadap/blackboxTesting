package com.blackbox.blackboxTesting;

import com.blackbox.blackboxTesting.dto.UserRegistrationRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

/**
 * Pruebas de Caja Negra para el endpoint de registro de usuarios
 * usando Partición de Equivalencia y Análisis de Valores Límite
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Pruebas de Caja Negra - Registro de Usuarios")
class BlackboxTestingApplicationTests {
	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	private static final String REGISTER_ENDPOINT = "/api/users/register";

	// Datos base válidos
	private UserRegistrationRequest createValidRequest() {
		return UserRegistrationRequest.builder()
				.username("user_test")
				.email("test@example.com")
				.password("Password123")
				.age(25)
				.build();
	}

	@Nested
	@DisplayName("Partición de Equivalencia - Username")
	class UsernameEquivalencePartition {

		@Test
		@DisplayName("✅ Clase Válida: username de 3-20 caracteres")
		void testUsernameValido() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setUsername("user_valid");
			request.setEmail("valid1@test.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isCreated())
					.andExpect(jsonPath("$.message", containsString("Usuario registrado")));
		}

		@Test
		@DisplayName("❌ Clase Inválida: username con menos de 3 caracteres")
		void testUsernameMuyCorto() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setUsername("ab");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.errors", hasItem(containsString("username"))));
		}

		@Test
		@DisplayName("❌ Clase Inválida: username con más de 20 caracteres")
		void testUsernameMuyLargo() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setUsername("usuario_muy_largo_123456");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.errors", hasItem(containsString("username"))));
		}

		@Test
		@DisplayName("❌ Clase Inválida: username con caracteres especiales")
		void testUsernameCaracteresInvalidos() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setUsername("user@123");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.errors", hasItem(containsString("username"))));
		}

		@Test
		@DisplayName("❌ Clase Inválida: username vacío")
		void testUsernameVacio() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setUsername("");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isBadRequest());
		}
	}

	@Nested
	@DisplayName("Partición de Equivalencia - Email")
	class EmailEquivalencePartition {

		@Test
		@DisplayName("✅ Clase Válida: email con formato correcto")
		void testEmailValido() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setEmail("valid@example.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isCreated());
		}

		@Test
		@DisplayName("❌ Clase Inválida: email sin @")
		void testEmailSinArroba() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setEmail("userexample.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.errors", hasItem(containsString("email"))));
		}

		@Test
		@DisplayName("❌ Clase Inválida: email sin dominio")
		void testEmailSinDominio() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setEmail("user@");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("❌ Clase Inválida: email con formato incorrecto")
		void testEmailFormatoIncorrecto() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setEmail("user@@example.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isBadRequest());
		}
	}

	@Nested
	@DisplayName("Partición de Equivalencia - Password")
	class PasswordEquivalencePartition {

		@Test
		@DisplayName("✅ Clase Válida: password cumple requisitos")
		void testPasswordValido() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setPassword("ValidPass123");
			request.setEmail("pass1@test.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isCreated());
		}

		@Test
		@DisplayName("❌ Clase Inválida: password sin mayúscula")
		void testPasswordSinMayuscula() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setPassword("password123");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.errors", hasItem(containsString("password"))));
		}

		@Test
		@DisplayName("❌ Clase Inválida: password sin minúscula")
		void testPasswordSinMinuscula() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setPassword("PASSWORD123");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.errors", hasItem(containsString("password"))));
		}

		@Test
		@DisplayName("❌ Clase Inválida: password sin número")
		void testPasswordSinNumero() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setPassword("PasswordAbc");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.errors", hasItem(containsString("password"))));
		}
	}

	@Nested
	@DisplayName("Partición de Equivalencia - Age")
	class AgeEquivalencePartition {

		@Test
		@DisplayName("✅ Clase Válida: edad entre 18 y 120")
		void testAgeValido() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setAge(25);
			request.setEmail("age1@test.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isCreated());
		}

		@Test
		@DisplayName("❌ Clase Inválida: edad menor a 18")
		void testAgeMenor18() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setAge(17);

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.errors", hasItem(containsString("age"))));
		}

		@Test
		@DisplayName("❌ Clase Inválida: edad mayor a 120")
		void testAgeMayor120() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setAge(121);

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.errors", hasItem(containsString("age"))));
		}

		@Test
		@DisplayName("❌ Clase Inválida: edad negativa")
		void testAgeNegativo() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setAge(-5);

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isBadRequest());
		}
	}

	@Nested
	@DisplayName("Análisis de Valores Límite - Username")
	class UsernameBoundaryValue {

		@Test
		@DisplayName("❌ Límite Mínimo - 1: 2 caracteres")
		void testUsernameLimiteMinMenos1() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setUsername("ab");
			request.setEmail("lim1@test.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("✅ Límite Mínimo: 3 caracteres")
		void testUsernameLimiteMin() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setUsername("abc");
			request.setEmail("lim2@test.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isCreated());
		}

		@Test
		@DisplayName("✅ Límite Mínimo + 1: 4 caracteres")
		void testUsernameLimiteMinMas1() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setUsername("abcd");
			request.setEmail("lim3@test.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isCreated());
		}

		@Test
		@DisplayName("✅ Límite Máximo - 1: 19 caracteres")
		void testUsernameLimiteMaxMenos1() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setUsername("a".repeat(19));
			request.setEmail("lim4@test.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isCreated());
		}

		@Test
		@DisplayName("✅ Límite Máximo: 20 caracteres")
		void testUsernameLimiteMax() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setUsername("a".repeat(20));
			request.setEmail("lim5@test.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isCreated());
		}

		@Test
		@DisplayName("❌ Límite Máximo + 1: 21 caracteres")
		void testUsernameLimiteMaxMas1() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setUsername("a".repeat(21));
			request.setEmail("lim6@test.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isBadRequest());
		}
	}

	@Nested
	@DisplayName("Análisis de Valores Límite - Age")
	class AgeBoundaryValue {

		@Test
		@DisplayName("❌ Límite Mínimo - 1: 17 años")
		void testAgeLimiteMinMenos1() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setAge(17);
			request.setEmail("age_lim1@test.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("✅ Límite Mínimo: 18 años")
		void testAgeLimiteMin() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setAge(18);
			request.setEmail("age_lim2@test.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isCreated());
		}

		@Test
		@DisplayName("✅ Límite Mínimo + 1: 19 años")
		void testAgeLimiteMinMas1() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setAge(19);
			request.setEmail("age_lim3@test.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isCreated());
		}

		@Test
		@DisplayName("✅ Límite Máximo - 1: 119 años")
		void testAgeLimiteMaxMenos1() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setAge(119);
			request.setEmail("age_lim4@test.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isCreated());
		}

		@Test
		@DisplayName("✅ Límite Máximo: 120 años")
		void testAgeLimiteMax() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setAge(120);
			request.setEmail("age_lim5@test.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isCreated());
		}

		@Test
		@DisplayName("❌ Límite Máximo + 1: 121 años")
		void testAgeLimiteMaxMas1() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setAge(121);
			request.setEmail("age_lim6@test.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isBadRequest());
		}
	}

	@Nested
	@DisplayName("Análisis de Valores Límite - Password")
	class PasswordBoundaryValue {

		@Test
		@DisplayName("❌ Límite Mínimo - 1: 7 caracteres")
		void testPasswordLimiteMinMenos1() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setPassword("Pass123");
			request.setEmail("pwd_lim1@test.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("✅ Límite Mínimo: 8 caracteres")
		void testPasswordLimiteMin() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setPassword("Pass1234");
			request.setEmail("pwd_lim2@test.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isCreated());
		}

		@Test
		@DisplayName("✅ Límite Máximo: 30 caracteres")
		void testPasswordLimiteMax() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setPassword("P" + "a".repeat(27) + "1"); // 30 chars
			request.setEmail("pwd_lim3@test.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isCreated());
		}

		@Test
		@DisplayName("❌ Límite Máximo + 1: 31 caracteres")
		void testPasswordLimiteMaxMas1() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setPassword("P" + "a".repeat(29) + "1"); // 31 chars
			request.setEmail("pwd_lim4@test.com");

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isBadRequest());
		}
	}

	@Nested
	@DisplayName("Casos Combinados")
	class CombinedTestCases {

		@Test
		@DisplayName("✅ Todos los campos válidos")
		void testTodosCamposValidos() throws Exception {
			UserRegistrationRequest request = UserRegistrationRequest.builder()
					.username("valid_user")
					.email("combined1@test.com")
					.password("ValidPass123")
					.age(30)
					.build();

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isCreated())
					.andExpect(jsonPath("$.username", is("valid_user")))
					.andExpect(jsonPath("$.email", is("combined1@test.com")));
		}

		@Test
		@DisplayName("✅ Todos los límites mínimos válidos")
		void testTodosLimitesMinimosValidos() throws Exception {
			UserRegistrationRequest request = UserRegistrationRequest.builder()
					.username("abc") // 3 chars
					.email("min@test.com")
					.password("Pass1234") // 8 chars
					.age(18)
					.build();

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isCreated());
		}

		@Test
		@DisplayName("✅ Todos los límites máximos válidos")
		void testTodosLimitesMaximosValidos() throws Exception {
			UserRegistrationRequest request = UserRegistrationRequest.builder()
					.username("a".repeat(20)) // 20 chars
					.email("max@test.com")
					.password("P" + "a".repeat(27) + "1") // 30 chars
					.age(120)
					.build();

			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isCreated());
		}

		@Test
		@DisplayName("❌ Email duplicado")
		void testEmailDuplicado() throws Exception {
			UserRegistrationRequest request = createValidRequest();
			request.setEmail("duplicate@test.com");

			// Primera vez debe funcionar
			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isCreated());

			// Segunda vez debe fallar
			mockMvc.perform(post(REGISTER_ENDPOINT)
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request)))
					.andExpect(status().isConflict())
					.andExpect(jsonPath("$.message", containsString("Email ya registrado")));
		}
	}

}
