package za.ac.cput.uniworksbackend.factory;

import za.ac.cput.uniworksbackend.domain.Application;
import za.ac.cput.uniworksbackend.domain.Job;
import za.ac.cput.uniworksbackend.domain.Student;
import za.ac.cput.uniworksbackend.util.Helper;

import java.math.BigDecimal;

public class ApplicationFactory {

    public static Application createApplication(
            Job job,
            Student student,
            String coverLetter,
            BigDecimal proposedRate,
            Application.ApplicationStatus status) {

        if (job == null) {
            return null;
        }

        if (student == null) {
            return null;
        }

        if (Helper.isNullOrEmpty(coverLetter)) {
            return null;
        }

        if (proposedRate == null || proposedRate.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        if (status == null) {
            return null;
        }

        return new Application.Builder()
                .setJob(job)
                .setStudent(student)
                .setCoverLetter(coverLetter)
                .setProposedRate(proposedRate)
                .setStatus(status)
                .build();
    }
}