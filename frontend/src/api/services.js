// One entry per microservice. Each runs as its own Spring Boot server on its own port.
// The order here is the order of the lines on the service map.

const env = import.meta.env;

export const SERVICES = {
  student: {
    id: "student",
    name: "student-service",
    title: "Student profiles",
    port: 8081,
    url: env.VITE_STUDENT_SERVICE_URL || "http://localhost:8081",
    database: "H2, in memory (studentdb)",
    owns: "Profiles, skills, CGPA and the portfolio summary",
    route: "/students",
    endpoints: [
      "GET /api/students",
      "POST /api/students",
      "PUT /api/students/{id}",
      "DELETE /api/students/{id}",
      "GET /api/students/{id}/portfolio",
    ],
  },
  project: {
    id: "project",
    name: "project-service",
    title: "Projects",
    port: 8083,
    url: env.VITE_PROJECT_SERVICE_URL || "http://localhost:8083",
    database: "H2, in memory (projectdb)",
    owns: "Portfolio projects, their status and featured flag",
    route: "/projects",
    endpoints: [
      "GET /api/projects?studentId=",
      "POST /api/projects",
      "PUT /api/projects/{id}/status",
      "PUT /api/projects/{id}/feature",
      "DELETE /api/projects/{id}",
    ],
  },
  user: {
    id: "user",
    name: "user-service",
    title: "Accounts",
    port: 8082,
    url: env.VITE_USER_SERVICE_URL || "http://localhost:8082",
    database: "MySQL (portfolio_users)",
    owns: "Sign-up and sign-in with BCrypt-hashed passwords",
    route: "/login",
    endpoints: [
      "POST /api/users",
      "POST /api/users/login",
      "GET /api/users",
      "GET /api/users/login-attempts",
    ],
  },
  message: {
    id: "message",
    name: "message-service",
    title: "Messages",
    port: 8084,
    url: env.VITE_MESSAGE_SERVICE_URL || "http://localhost:8084",
    database: "H2, in memory (messagedb)",
    owns: "Contact-form messages and each student's inbox",
    route: "/messages",
    endpoints: [
      "POST /api/messages",
      "GET /api/messages?studentId=",
      "PUT /api/messages/{id}/read",
      "DELETE /api/messages/{id}",
    ],
  },
};

export const SERVICE_LIST = Object.values(SERVICES);

export const API_KEY = env.VITE_API_KEY || "";
export const API_KEY_HEADER = "X-API-KEY";
