SMF BACKEND - FINAL OWNER ARCHITECTURE

Spring Boot + MongoDB backend.

Run from this folder:

mvn spring-boot:run

or run SocietyMaintenanceApplication from Eclipse/STS.

Final roles:
1. ADMIN - Owner Management only at the application UI.
2. OWNER - Operational society management for the owner's own data.
3. CLIENT - Connected to an OWNER through ownerId.

Multiple owners are supported. Operational MongoDB documents use ownerId for owner-specific data.
