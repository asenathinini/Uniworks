package za.ac.cput.uniworksbackend.factory;

import za.ac.cput.uniworksbackend.domain.Application;
import za.ac.cput.uniworksbackend.domain.JobAssignment;

public class JobAssignmentFactory {

    public static JobAssignment createJobAssignment(
            Application application,
            JobAssignment.AssignmentStatus status) {

        if (application == null) {
            return null;
        }

        if (status == null) {
            return null;
        }

        return new JobAssignment.Builder()
                .setApplication(application)
                .setStatus(status)
                .build();
    }
}