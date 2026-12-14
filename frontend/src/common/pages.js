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
    {path: "/teams", label: "Hold", icon: "i-users", nav: true, render: TeamPage},
    {path: "/teams/:id", label: "Hold", icon: "i-users", nav: false, render: TeamDetailPage},
    {path: "/checkin", label: "Tjek ind", icon: "i-home", nav: false, roles: ["ROLE_TABLET"], render: CheckInPage},
    {path: "/checkin/1", label: "Tjek ind", icon: "i-check", nav: false, roles: ["ROLE_TABLET"], render: CheckInNamesPage},
];