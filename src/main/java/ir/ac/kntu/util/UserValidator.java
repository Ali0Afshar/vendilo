package ir.ac.kntu.util;

public class UserValidator {
    public static boolean isValidName(String name) {
        if (name == null) {
            return false;
        }

        return name.matches("^[A-Za-z ]{2,}$");
    }

    public static boolean isValidUsername(String username) {
        if (username == null) {
            return false;
        }

        return username.matches("^[a-zA-Z0-9_-]{4,}$");
    }

    public static boolean isValidStoreTitle(String storeTitle) {
        if (storeTitle == null) {
            return false;
        }

        return storeTitle.matches("^[A-Za-z ]{2,}$");
    }

    public static boolean isValidNationalCode(String nationalCode) {
        if (nationalCode == null) {
            return false;
        }

        return nationalCode.matches("\\d{10}");
    }

    public static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }

        return email.matches("^[\\w.-]+@[\\w.-]+\\.\\w{2,}$");
    }

    public static boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null) {
            return false;
        }

        return phoneNumber.matches("^0\\d{10}$") || phoneNumber.matches("^\\+98\\d{10}$");
    }

    public static boolean isValidPassword(String password) {
        if (password == null) {
            return false;
        }

        String pattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+=<>?{}\\[\\]~`|\\\\/:;\"',.-]).{8,}$";
        return password.matches(pattern);
    }
}
