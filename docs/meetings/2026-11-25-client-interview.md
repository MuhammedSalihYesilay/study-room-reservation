# Client Interview Record

## Study Room and Laboratory Reservation System

| Item | Details |
|---|---|
| **Date** | 25 November 2026 |
| **Format** | Face-to-face meeting |
| **Simulated client (role-player)** | Mehmet Balcı (220316008). A student of Group 20 in the same course, who played the role of the library / laboratory administrator in this interview. |
| **Interviewers** | Batuhan Tunç (Product Owner), Muhammed Salih Yeşilay (Scrum Master) |
| **Team** | Group 21 |
| **Project topic** | Study Room and Laboratory Reservation (Topic 1) |
| **Sprint** | Sprint 1 (23 November – 6 December 2026) |

> **Record and scope note:** The Sprint Planning record of 23 November 2026 defines the project topic as "Study Room and Laboratory Reservation". The system therefore covers study rooms and laboratories that are open for reservation, not only library rooms. "Library" must not be used as the name of the whole project.
>
> The course guide allows the client to be simulated and allows another team to provide the role-player. Mehmet Balcı is not a real library or laboratory administrator but a student from another team who took on this role. Client statements in this record are **simulated client statements**. Details that the client did not state are not presented as client statements; they are marked separately as team decisions.

---

## 1. Purpose of the meeting

The purpose of the meeting was to identify the basic needs for using the university's study rooms and reservable laboratories, and to clarify the user roles, the reservation flow and the core business rules the system must enforce.

Topics discussed:

- Users viewing available study rooms and laboratories.
- Creating a reservation for an available resource.
- Preventing overlapping reservations for the same resource.
- Respecting opening and closing hours.
- Users cancelling their own reservations.
- The administrator viewing and managing all reservations.
- Permissions of the student and academic staff roles.

## 2. Project scope and user roles

The system will let users view study rooms and laboratories that are open for reservation, create reservations for available time slots and cancel their own reservations. The administrator will be able to view the reservations in the system and perform the necessary management actions.

| User role | Responsibility in the system |
|---|---|
| **Student** | Views study rooms; creates reservations for their own use and cancels their own reservations. |
| **Academic staff / laboratory staff** | Views laboratories; creates reservations for their own use and cancels their own reservations. |
| **Library / laboratory administrator** | Views resources and all reservations; cancels reservations with administrator authority when necessary. |

### 2.1. Rules for students and academic staff

The first version will not define different reservation durations or different cancellation limits for students and academic staff. Every user is subject to the same basic time, duration and overlap rules for the resource being reserved. The main difference between user roles is the resources they can access and their management permissions.

This keeps the reservation rules understandable and testable for everyone. Only the administrator role can view all reservations and cancel them when necessary.

### 2.2. Additional approval for laboratories

Within the MVP, standard reservable laboratories will not require separate administrator approval for each reservation. A user can create a reservation for a laboratory shown as available, following the general reservation rules.

A separate approval workflow for controlled laboratories that require special safety, equipment authorisation or departmental permission is not included in the first version. If such a need arises, it should be handled as a change request for a later version. This decision does not mean that all laboratories are open to everyone without conditions; it only means that the MVP does not automate a special approval process.

## 3. Reservation rules

### 3.1. Opening hours

- Opening time: **08:00**
- Closing time: **23:00**
- The start and end of a reservation must fall within this window.
- A reservation cannot start before 08:00 or end after 23:00.
- The start time of a reservation must be before its end time.

**Source:** Simulated client statement (Mehmet Balcı).

### 3.2. Maximum reservation duration

- The maximum duration of a single reservation is **4 hours**.
- A single reservation request longer than four hours must be rejected by the system.
- If needed, a user may create a new reservation for a different time slot, subject to availability; this must not be used to bypass the overlap rule or any other rule.

**Source:** The four-hour limit was stated and confirmed by the simulated client (Mehmet Balcı).

### 3.3. Cancellation

- A user must be able to cancel their own reservation **at least 30 minutes before** its start time.
- When less than 30 minutes remain before the start, a regular user must not be able to cancel.
- The administrator must be able to cancel any reservation with administrator authority when necessary.
- The time slot of a cancelled reservation must become available again.

**Source:** The 30-minute cancellation limit was stated and confirmed by the simulated client (Mehmet Balcı). Administrator cancellation is a separate authority and is not subject to the users' 30-minute limit.

### 3.4. Overlapping reservations

- Two active reservations with overlapping time intervals must not exist for the same study room or laboratory.
- A new reservation that starts exactly when another one ends must be allowed.
- If two simultaneous requests arrive for the same resource and time slot, the system must accept only one and reject the other because of the overlap.
- Cancelled reservations must not prevent new reservations.

## 4. Core system capabilities

1. Users must be able to list the study rooms and laboratories open for reservation.
2. Users must be able to view the availability of resources for a selected date and time.
3. Authorised users must be able to create a reservation for an available resource.
4. The system must reject requests outside opening hours, with an invalid duration, or longer than the four-hour maximum.
5. The system must prevent overlapping active reservations for the same resource.
6. Users must be able to cancel their own reservations until at least 30 minutes before the start.
7. The administrator must be able to view all reservations and cancel any reservation with administrator authority.
8. The time slot of a cancelled reservation must become available again.
9. Simultaneous reservation requests must not create a double booking for the same resource.

## 5. Decisions recorded in the meeting

| Topic | Decision / value | Source |
|---|---|---|
| Project scope | Study rooms and reservable laboratories | Consistent with the 23 November Sprint Planning |
| Simulated client | Mehmet Balcı (Group 20 student, in the administrator role) | Meeting information |
| Meeting format | Face-to-face | Meeting information |
| Opening time | 08:00 | Simulated client statement |
| Closing time | 23:00 | Simulated client statement |
| Maximum reservation duration | 4 hours | Simulated client statement |
| User cancellation limit | At least 30 minutes before the start | Simulated client statement |
| Student / academic staff rules | Same basic duration and cancellation rules | Team decision for the MVP |
| Special approval for laboratories | No extra approval for standard reservations; controlled-laboratory approval workflow is outside the MVP | MVP scope decision |
| Administrator authority | View all reservations and cancel when necessary | Function within project scope |

## 6. Features out of scope

To keep the first version manageable and testable, the following features are not part of the MVP:

- Integration with external calendar applications.
- Recurring or weekly reservations.
- E-mail and SMS notifications.
- Integration with the real university authentication system.
- A separate approval workflow for laboratories requiring special safety or equipment authorisation.
- Payments and physical door / access control.

Book lending, book returns and catalogue management are also outside the scope of this project; the project focuses on reservation management.

## 7. Items to carry into requirements and tests

The following test cases must be transferred to the requirements table and to automated tests to verify the rules identified in the interview.

| Test case | Expected result |
|---|---|
| Reservation starting before 08:00 | The system rejects the request. |
| Reservation ending after 23:00 | The system rejects the request. |
| Reservation of exactly 4 hours | Accepted if all other rules are satisfied. |
| Reservation longer than 4 hours | The system rejects the request. |
| Start time equal to or later than end time | The system rejects the request. |
| Second, overlapping reservation for the same resource | The system rejects the second request. |
| Reservation starting exactly when the first one ends | Accepted if all other rules are satisfied. |
| User cancellation at least 30 minutes before the start | Cancellation is accepted. |
| User cancellation less than 30 minutes before the start | Regular user cancellation is rejected. |
| Cancellation by the administrator | The authorised administrator can perform it. |
| Time slot of a cancelled reservation | The resource is shown as available again. |
| Two simultaneous requests for the same resource and slot | At most one active reservation is created. |
| Student and academic staff exceeding the duration limit | The request is rejected for both roles. |

## 8. Action items

| Action | Owner | Expected output |
|---|---|---|
| Use the study room and laboratory scope consistently in all project documents | Batuhan Tunç | Updated scope and stakeholder documents |
| Transfer user roles and permissions into the requirements table | Batuhan Tunç | Stakeholder and requirement records |
| Define the 08:00–23:00 opening hours as a business rule | Batuhan Tunç | Requirement record and boundary tests |
| Document the 4-hour maximum duration and the 30-minute cancellation rule as client-sourced business rules | Batuhan Tunç | Business rules with recorded sources |
| Turn the overlap, simultaneous-request, duration and cancellation scenarios into tests | Development team | Automated tests |
| Record the special laboratory approval need as out of scope / to be considered later | Batuhan Tunç | Scope and assumption record |

## 9. Conclusion

The interview established that the system provides a common reservation flow for study rooms and reservable laboratories: users can view available resources, create reservations without conflicts and cancel their own reservations. The administrator can view all reservations and cancel them when necessary.

The simulated client stated opening hours of 08:00–23:00, a maximum reservation duration of 4 hours and a user cancellation limit of at least 30 minutes before the start. Students and academic staff follow the same basic reservation rules, and standard laboratory reservations have no separate approval step (team decision).

---

## Documentation note

This is the English version of the working record of the 25 November 2026 interview; the original working notes were taken in Turkish. The client role is simulated and the role-player is a student from another team. No topic that was not actually discussed in the interview is presented as a client statement.
