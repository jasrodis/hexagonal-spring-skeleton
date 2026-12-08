package io.github.jasrodis.blueprint.customer.api;

import io.github.jasrodis.blueprint.support.TestJwt;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TestWebUser {
    public static final String TEST_USER_TOKEN = TestJwt.bearer("test", "USER");
    public static final String TEST_ADMIN_TOKEN = TestJwt.bearer("admin", "USER", "ADMIN");
}
