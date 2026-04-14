package Code.banana.engine;

public class Session {
    private static String loggedInUser;
    private static boolean isGuest = false;

    public static String getLoggedInUser() { return loggedInUser; }
    public static void setLoggedInUser(String username) { loggedInUser = username; isGuest = false; }
    public static void setGuestUser(String name) { loggedInUser = name; isGuest = true; }
    public static boolean isGuest() { return isGuest; }
    public static boolean isUserLoggedIn() { return loggedInUser != null && !loggedInUser.isEmpty(); }
    public static void logout() { loggedInUser = null; isGuest = false; }
}
