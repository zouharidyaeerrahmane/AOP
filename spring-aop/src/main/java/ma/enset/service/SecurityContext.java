package ma.enset.service;

public class SecurityContext {
    private static String[] roles = {};

    private SecurityContext() {
    }

    public static void authenticate(String username, String password, String[] userRoles) {
        roles = new String[0];
        if ("root".equals(username) && "1234".equals(password)) {
            roles = userRoles.clone();
            return;
        }
        throw new SecurityException("Access denied");
    }

    public static boolean hasRole(String role) {
        for (String userRole : roles) {
            if (userRole.equals(role)) {
                return true;
            }
        }
        return false;
    }
}
