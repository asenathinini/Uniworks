package za.ac.cput.uniworksbackend.factory;


import za.ac.cput.uniworksbackend.domain.User;
import za.ac.cput.uniworksbackend.util.Helper;

public class UserFactory {

    public static User createUser(String fullName, String email,
                                  String passwordHash, String phone,
                                  User.UserRole role) {


        if (Helper.isNullOrEmpty(fullName)) {
            return null;
        }

        if (Helper.isNullOrEmpty(email)) {
            return null;
        }

        if (Helper.isNullOrEmpty(passwordHash)) {
            return null;
        }

        if (role == null) {
            return null;
        }

        return new User.Builder()
                .setFullName(fullName)
                .setEmail(email)
                .setPasswordHash(passwordHash)
                .setPhone(phone)
                .setRole(role)
                .build();
    }
}