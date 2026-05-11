package com.arogyanidhi.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "eligibility_history")
public class EligibilityHistoryEntity {
    @PrimaryKey(autoGenerate = true)
    public final long id;
    public final long userId;
    public final long checkedAt;
    public final int annualIncome;
    public final boolean hasBplCard;
    public final String occupation;
    public final String residenceType;
    public final boolean hasSeniorCitizen;
    public final boolean hasDisability;
    public final int familyMembers;
    public final String eligibleSchemeIds;

    public EligibilityHistoryEntity(
            long id,
            long userId,
            long checkedAt,
            int annualIncome,
            boolean hasBplCard,
            String occupation,
            String residenceType,
            boolean hasSeniorCitizen,
            boolean hasDisability,
            int familyMembers,
            String eligibleSchemeIds
    ) {
        this.id = id;
        this.userId = userId;
        this.checkedAt = checkedAt;
        this.annualIncome = annualIncome;
        this.hasBplCard = hasBplCard;
        this.occupation = occupation;
        this.residenceType = residenceType;
        this.hasSeniorCitizen = hasSeniorCitizen;
        this.hasDisability = hasDisability;
        this.familyMembers = familyMembers;
        this.eligibleSchemeIds = eligibleSchemeIds;
    }
}
