package com.edu.project.unitTest.interceptor;

import com.edu.project.config.InterceptorConfig;
import com.edu.project.dto.UserInfoDto;
import com.edu.project.unitTest.*;
import com.edu.project.interceptor.AuthInterceptor;
import com.edu.project.interceptor.LogInterceptor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.handler.MappedInterceptor;
import org.springframework.web.util.ServletRequestPathUtils;

import java.net.URI;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class AuthInterceptorTest {

        private AuthInterceptor interceptor;
        private MappedInterceptor mappedInterceptor;

        private MockHttpServletRequest request;
        private MockHttpServletResponse response;

        @BeforeEach
        void setUp() {

                interceptor = new AuthInterceptor();

                response = new MockHttpServletResponse();

                InterceptorConfig config = new InterceptorConfig();

                ReflectionTestUtils.setField(
                                config, "authInterceptor", interceptor);

                ReflectionTestUtils.setField(
                                config, "logInterceptor", new LogInterceptor());

                TestRegistry registry = new TestRegistry();

                config.addInterceptors(registry);

                mappedInterceptor = registry.getRegisteredInterceptors()
                                .stream()
                                .filter(MappedInterceptor.class::isInstance)
                                .map(MappedInterceptor.class::cast)
                                .filter(m -> m.getInterceptor() == interceptor)
                                .findFirst()
                                .orElseThrow();
        }

        // ========== REUSABLE HELPERS ==========

        private static class TestRegistry
                        extends InterceptorRegistry {

                public List<Object> getRegisteredInterceptors() {
                        return super.getInterceptors();
                }
        }

        private void prepareRequest(
                        String method, String uri, String role) {

                request = new MockHttpServletRequest(method, uri);

                if (!"GUEST".equals(role)) {

                        UserInfoDto user = UserInfoDto.fromAccount(
                                        AccountFixture.student());

                        user.setRole(role);

                        request.getSession()
                                        .setAttribute("currentUser", user);
                }
        }

        private boolean checkAccess() throws Exception {

                ServletRequestPathUtils.parseAndCache(request);

                // URL không được đăng ký thì AuthInterceptor
                // không được thực thi.
                if (!mappedInterceptor.matches(request)) {
                        return true;
                }

                return interceptor.preHandle(
                                request, response, new Object());
        }

        private String redirectedPath() {

                assertNotNull(response.getRedirectedUrl());

                return URI.create(response.getRedirectedUrl())
                                .getPath();
        }

        // ========== DECISION TABLE ==========

        private static Stream<Arguments> rule(
                        String uri,
                        boolean guest,
                        boolean student,
                        boolean consultant,
                        boolean admin) {

                return Stream.of(
                                Arguments.of("GUEST", uri, guest),
                                Arguments.of("STUDENT", uri, student),
                                Arguments.of("CONSULTANT", uri, consultant),
                                Arguments.of("ADMIN", uri, admin));
        }

        static Stream<Arguments> permissionCases() {

                // Thứ tự: Guest, Student, Consultant, Admin

                return Stream.of(

                                rule("/admin/category",
                                                false, false, false, true),

                                rule("/consultant/schedule",
                                                false, false, true, true),

                                rule("/booking/list",
                                                false, true, false, false),

                                rule("/account/profile",
                                                false, true, true, true),

                                rule("/cart/view",
                                                true, true, false, false),

                                rule("/home/index",
                                                true, true, true, true),

                                rule("/consultation/list",
                                                true, true, true, true),

                                rule("/auth/login",
                                                true, true, true, true),

                                rule("/account/sign-up",
                                                true, true, true, true),

                                rule("/account/forgot-password",
                                                true, true, true, true)

                ).flatMap(stream -> stream);
        }

        // ========== TEST METHODS ==========

        @ParameterizedTest(name = "[{index}] {0} | {1} | Allowed: {2}")
        @MethodSource("permissionCases")
        void shouldEnforceRolePermissions(
                        String role,
                        String uri,
                        boolean expectedAllowed) throws Exception {

                // Arrange
                prepareRequest("GET", uri, role);

                // Act
                boolean actualAllowed = checkAccess();

                // Assert
                assertEquals(expectedAllowed, actualAllowed,
                                role + " truy cập " + uri);

                if (expectedAllowed) {

                        assertNull(response.getRedirectedUrl());

                } else {

                        assertTrue(response.getStatus() >= 300
                                        && response.getStatus() < 400);

                        assertNotNull(response.getRedirectedUrl());

                        if ("GUEST".equals(role)) {
                                assertEquals("/auth/login",
                                                redirectedPath());
                        }
                }
        }

        // TC_CAT_10, TC_CAT_11
        // Kiểm tra đúng URL theo Test Plan
        @ParameterizedTest
        @ValueSource(strings = { "STUDENT", "CONSULTANT" })
        void shouldRedirectToAccessDenied(
                        String role) throws Exception {

                // Arrange
                prepareRequest("GET", "/admin/category", role);

                // Act
                boolean allowed = checkAccess();

                // Assert
                assertFalse(allowed);

                assertEquals("/auth/access-denied",
                                redirectedPath());
        }

        // Guest truy cập URL có query string
        @Test
        void shouldSaveOriginalUrl_whenGuestAccessProtectedPage()
                        throws Exception {

                // Arrange
                prepareRequest(
                                "GET", "/admin/category", "GUEST");

                request.setQueryString("editId=1");

                // Act
                boolean allowed = checkAccess();

                // Assert
                assertFalse(allowed);

                assertEquals("/auth/login", redirectedPath());

                assertEquals(
                                "/admin/category?editId=1",
                                request.getSession()
                                                .getAttribute("securityUri"));
        }

        // Guest checkout nhưng chưa đăng nhập
        @Test
        void shouldSaveCartUrl_whenGuestCheckout()
                        throws Exception {

                // Arrange
                prepareRequest(
                                "POST", "/booking/checkout", "GUEST");

                // Act
                boolean allowed = checkAccess();

                // Assert
                assertFalse(allowed);

                assertEquals("/auth/login", redirectedPath());

                assertEquals(
                                "/cart/view",
                                request.getSession()
                                                .getAttribute("securityUri"));
        }

        // Không lưu POST URL thông thường để tránh lỗi 405
        @Test
        void shouldNotSavePostUrl_whenGuestIsBlocked()
                        throws Exception {

                // Arrange
                prepareRequest(
                                "POST", "/admin/category/save", "GUEST");

                // Act
                boolean allowed = checkAccess();

                // Assert
                assertFalse(allowed);

                assertEquals("/auth/login", redirectedPath());

                assertNull(request.getSession()
                                .getAttribute("securityUri"));
        }
}