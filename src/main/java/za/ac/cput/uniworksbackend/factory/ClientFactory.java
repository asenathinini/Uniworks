package za.ac.cput.uniworksbackend.factory;

import za.ac.cput.uniworksbackend.domain.Client;
import za.ac.cput.uniworksbackend.domain.User;
import za.ac.cput.uniworksbackend.util.Helper;

public class ClientFactory {

    public static Client createClient(
            User user,
            String companyName,
            String bio,
            String location,
            String profileImage) {

        if (user == null) {
            return null;
        }

        if (Helper.isNullOrEmpty(companyName)) {
            return null;
        }

        return new Client.Builder()
                .setUser(user)
                .setCompanyName(companyName)
                .setBio(bio)
                .setLocation(location)
                .setProfileImage(profileImage)
                .build();
    }
}