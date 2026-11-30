package za.ac.cput.uniworksbackend.factory;

import za.ac.cput.uniworksbackend.domain.Skill;
import za.ac.cput.uniworksbackend.util.Helper;

public class SkillFactory {

    public static Skill createSkill(
            String skillName,
            String description) {

        if (Helper.isNullOrEmpty(skillName)) {
            return null;
        }

        return new Skill.Builder()
                .setSkillName(skillName)
                .setDescription(description)
                .build();
    }
}