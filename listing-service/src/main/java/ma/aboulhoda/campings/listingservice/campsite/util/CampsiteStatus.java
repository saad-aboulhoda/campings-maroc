package ma.aboulhoda.campings.listingservice.campsite.util;

public enum CampsiteStatus {
    /** Visible to its host only. */
    DRAFT,
    /** Listed in search and open for booking. */
    PUBLISHED,
    /** Hidden and no longer bookable. */
    ARCHIVED
}
