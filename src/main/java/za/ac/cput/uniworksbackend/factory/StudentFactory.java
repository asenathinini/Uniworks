package za.ac.cput.uniworksbackend.factory;

import za.ac.cput.uniworksbackend.domain.Student;
import za.ac.cput.uniworksbackend.domain.User;
import za.ac.cput.uniworksbackend.util.Helper;

public class StudentFactory {

    public static Student createStudent(
            User user,
            String bio,
            String course,
            String institution,
            String location,
            String profileImage) {

        if (user == null) {
            return null;
        }

        if (Helper.isNullOrEmpty(course)) {
            return null;
        }

        if (Helper.isNullOrEmpty(institution)) {
            return null;
        }

        return new Student.Builder()
                .setUser(user)
                .setBio(bio)
                .setCourse(course)
                .setInstitution(institution)
                .setLocation(location)
                .setProfileImage(profileImage)
                .build();
    }
}
