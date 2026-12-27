<template id="app-layout">
  <div class="app-layout">
    <div class="container">
      <!-- Start of navbar -->
      <nav class="navbar navbar-expand-lg navbar-light">

        <div class="collapse navbar-collapse show" id="navbarSupportedContent">

          <ul class="navbar-nav me-auto">

            <template v-if="userRole === 'ADMINISTRATOR'">
              <li class="nav-item">
                <a class="navbar-brand" href="/admin">Home</a>
              </li>

              <li class="nav-item">
                <a class="nav-link" href="/users">Users</a>
              </li>

              <li class="nav-item">
                <a class="nav-link" href="/activities">Activities</a>
              </li>

              <li class="nav-item">
                <a class="nav-link" href="/statistics">Statistics</a>
              </li>

            </template>

          </ul>

          <button class="btn btn-outline-danger" @click="logout">
            Logout
          </button>

        </div>
      </nav>
      <!--End of nav bar-->
      <!--Start of main content area-->
      <div class="content mt-3">
        <div class="container-fluid">
          <slot></slot>
        </div>
      </div>
      <!--End of main content area-->
    </div>
  </div>
</template>

<script>
app.component("app-layout", {
  template: "#app-layout",
  data() {
    return {
      userRole: null
    };
  },
  created() {
    axios.get("/api/users/me")
        .then(response => {
          this.userRole = response.data.role;
        })
        .catch(() => {
          this.userRole = null;
        });
  },
  methods: {
    logout() {
      axios.post("/api/auth/logout")
          .then(() => {
            window.location.href = "/";
          })
          .catch(error => {
            console.error("Error logging out:", error);
            alert("Error while logging out.");
          });
    }
  }

});
</script>

<style>
html, body {
  margin: 0;
  min-height: 100%;
  background-color: #F1F7F1 !important;
}

.app-layout {
  min-height: 100vh;
  background-color: #F1F7F1;
}

/* Navigation bar */
.navbar {
  background-color: #FFFFFF !important;
  border: none;
  border-bottom: 1px solid #E1EDE1;
  box-shadow: 0 3px 12px rgba(40, 90, 50, 0.06);
  padding: 14px 22px;
}

/* Navigation links */
.navbar a {
  color: #53665A !important;
  font-weight: 500;
  transition: color 0.2s ease;
}

.navbar a:hover {
  color: #4C9B65 !important;
  text-decoration: none;
}

/* Active navigation item */
.navbar .active a {
  color: #28613C !important;
  font-weight: 700;
}

/* Main cards */
.card {
  background-color: #FFFFFF !important;
  border: 1px solid #E1EDE1;
  border-radius: 14px;
  box-shadow: 0 4px 14px rgba(40, 90, 50, 0.07);
  overflow: hidden;
}

/* Card header */
.card-header {
  background-color: #FFFFFF !important;
  border-bottom: 1px solid #E8F0E8;
  color: #28613C;
  font-weight: 600;
  padding: 18px 22px;
}

/* Card body */
.card-body {
  background-color: #FFFFFF !important;
  padding: 22px;
}

/* Card footer */
.card-footer {
  background-color: #F8FBF8 !important;
  border-top: 1px solid #E8F0E8;
  padding: 20px;
}
/* Main buttons */
.btn-success,
.btn-primary {
  background-color: #4C9B65 !important;
  border-color: #4C9B65 !important;
  color: #FFFFFF !important;
}

.btn-success:hover,
.btn-primary:hover {
  background-color: #28613C !important;
  border-color: #28613C !important;
}

/* Icon buttons */
.btn-info.btn-simple.btn-link {
  color: #4C9B65 !important;
}

.btn-info.btn-simple.btn-link:hover {
  color: #28613C !important;
}

/* Add button */
button[title="Add"] {
  color: #4C9B65 !important;
}
/* Form inputs */
.form-control {
  border: 1px solid #DCE8DC;
  border-radius: 8px;
}

.form-control:focus {
  border-color: #75B887;
  box-shadow: 0 0 0 0.2rem rgba(76, 155, 101, 0.15);
}
/* Page headings */
h1, h2, h3, h4, h5 {
  color: #28613C;
}

/* Card headings */
.card-header {
  font-size: 1.05rem;
  letter-spacing: 0.2px;
}

/* Section headings */
.card-footer p {
  color: #28613C;
  font-weight: 600;
}

</style>