ALTER TYPE "incident_category" ADD VALUE 'STREETLIGHT_OUT';
ALTER TYPE "incident_category" ADD VALUE 'CCTV_BROKEN';

ALTER TABLE "emergency_contact"
ADD COLUMN "relationship" VARCHAR(50);
