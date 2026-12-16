import {HomePage} from "../home/home-page.js";
import {LoginPage} from "../auth/login-page.js";
import {MemberPage} from "../member/member-page.js";
import {MemberListPage} from "../member/member-list-page.js";
import {RegisterPage} from "../auth/register-page.js";
import {EventCreatePage} from "../event/event-create-page.js";
import {EventCalendarPage} from "../event/event-calendar-page.js";
import {TeamDetailPage} from "../team/team-detail-page.js";
import {TeamPage} from "../team/team-page.js";
import {GradingPage} from "../grading/grading-page.js";
import {CheckInNamesPage, CheckInPage} from "../attendance/checkin-page.js";
import {MemberChildrenPage} from "../member/member-children-page.js";
import {renderMyRegistration, renderParticipants} from "../event/event-registration.js";
import {EventPage} from "../event/event-page.js";

export function NotFoundPage() {
    const div = document.createElement("div");
    const h1 = document.createElement("h1");
    h1.textContent = "Siden findes ikke";
    const a = document.createElement("a");
    a.href = "/";
    a.textContent = "Gå til forsiden";
    a.setAttribute("data-navigo", "");
    div.append(h1, a);
    return div;
}

// MIDLERTIDIG: slettes igen i næste task
function EventRegistrationPreview() {
    const div = document.createElement("div");
    div.className = "stack stack--lg";

    const event = {id: 1, startsAt: "2026-12-20T17:00:00", registrationDeadline: "2026-12-19T20:00:00", registrationMode: "SELF_SIGNUP"};
    const preRegisteredEvent = {id: 2, startsAt: "2026-12-20T17:00:00", registrationMode: "PRE_REGISTERED"};
    const instructorEvent = {id: 3, startsAt: "2026-12-20T17:00:00", registrationMode: "INSTRUCTOR_SELECTED"};

    div.append(
        // åben: to børn, ét tilmeldt og ét ikke
        renderMyRegistration(event, {open: true, members: [
                {memberId: 1, firstName: "Emil", lastName: "Holm", registered: true},
                {memberId: 2, firstName: "Ida", lastName: "Holm", registered: false}
            ]}),
        // låst
        renderMyRegistration(event, {open: false, members: [
                {memberId: 3, firstName: "Mads", lastName: "Andersen", registered: true}
            ]}),
        renderMyRegistration(preRegisteredEvent, {open: true, members: [
                {memberId: 4, firstName: "Marcus", lastName: "Andersen", registered: true}
            ]}),
        renderMyRegistration(instructorEvent, {open: false, members: []}),
        // deltagere, med liste og tom
        renderParticipants([{displayName: "Emil H."}, {displayName: "Emma J."}, {displayName: "Mads A."}]),
        renderParticipants([])
    );

    return div;
}

// Hver side: sti, tekst i menuen, om den skal vises i menuen, om den kan ses uden login, og funktionen der bygger den
export const pages = [
    {path: "/", label: "Oversigt", icon: "i-home", nav: true, render: HomePage},
    {path: "/login", label: "Log ind", icon: "i-person", nav: false, public: true, render: LoginPage},
    {path: "/members/mine", label: "Min profil", icon: "i-person", nav: true, roles: ["ROLE_MEMBER"], render: () => MemberPage({id: "mine"})},
    {path: "/children", label: "Mine børn", icon: "i-users", nav: true, roles: ["ROLE_PARENT"], render: MemberChildrenPage},
    {path: "/members/:id/gradings/new", label: "Registrér graduering", icon: "i-user", nav: false, roles: ["ROLE_ADMIN", "ROLE_INSTRUCTOR"], render: GradingPage},
    {path: "/members/:id", label: "Medlem", icon: "i-user", nav: false, render: MemberPage},
    {path: "/members", label: "Medlemmer", icon: "i-users", nav: true, roles: ["ROLE_ADMIN", "ROLE_INSTRUCTOR"], render: MemberListPage},
    {path: "/register", label: "Opret konto", icon: "i-user", nav: false, public: true, render: RegisterPage},
    {path: "/events", label: "Kalender", icon: "i-calendar", nav: true, render: EventCalendarPage},
    {path: "/events/new", label: "Opret event", icon: "i-plus", nav: false, roles: ["ROLE_ADMIN", "ROLE_INSTRUCTOR"], render: EventCreatePage},
    {path: "/events/preview", label: "Preview", icon: "i-calendar", nav: false, render: EventRegistrationPreview}, // MIDLERTIDIG slettes i næste task
    {path: "/events/:id", label: "Event", icon: "i-calendar", nav: false, render: EventPage},
    {path: "/teams", label: "Hold", icon: "i-users", nav: true, render: TeamPage},
    {path: "/teams/:id", label: "Hold", icon: "i-users", nav: false, render: TeamDetailPage},
    {path: "/checkin", label: "Tjek ind", icon: "i-check", nav: false, roles: ["ROLE_TABLET"], render: CheckInPage},
    {path: "/checkin/:id", label: "Tjek ind", icon: "i-check", nav: false, roles: ["ROLE_TABLET"], render: CheckInNamesPage},
];