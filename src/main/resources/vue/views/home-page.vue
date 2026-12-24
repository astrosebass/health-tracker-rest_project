<!-- the "home-page" element is passed as a parameter to VueComponent in the ServerConfig file -->

<template id="home-page">
  <div class="home-page">

    <header class="hero-header">
      <div class="container d-flex justify-content-between align-items-center">
        <div class="brand">
          <i class="fa-solid fa-heart-pulse"></i>
          HealthTracker
        </div>
        <span class="header-tagline">YOUR HEALTH JOURNEY</span>
      </div>
    </header>

    <section class="hero-section">
      <div class="container">
        <div class="row align-items-center">

          <div class="col-lg-6 hero-content">
            <span class="welcome-label">
              WELCOME TO HEALTH TRACKER
            </span>

            <h1>
              A healthier you
              <span>starts today.</span>
            </h1>

            <p class="hero-description">
              Track your activities, monitor your progress
              and take control of your wellbeing.
            </p>

            <div class="features">
              <div class="feature">
                <i class="fa-solid fa-person-running"></i>
                <span>Track</span>
              </div>

              <div class="feature">
                <i class="fa-solid fa-chart-line"></i>
                <span>Improve</span>
              </div>

              <div class="feature">
                <i class="fa-solid fa-heart"></i>
                <span>Stay healthy</span>
              </div>
            </div>
          </div>

          <div class="col-lg-6 hero-image">
            <img
                src="https://images.unsplash.com/photo-1538805060514-97d9cc17730c?w=1000"
                alt="Person running outdoors">
          </div>

        </div>
      </div>
    </section>

    <section class="login-section">
      <div class="login-card">

        <div class="login-heading">
          <h2>Welcome back!</h2>
          <p>Please sign in to continue.</p>
        </div>

        <form @submit.prevent="handleLogin">

          <div class="form-group">
            <label>Email address</label>
            <input
                v-model="email"
                type="email"
                class="form-control"
                placeholder="Enter your email"
                required>
          </div>

          <div class="form-group">
            <label>Password</label>
            <input
                v-model="password"
                type="password"
                class="form-control"
                placeholder="Enter your password"
                required>
          </div>

          <button type="submit" class="login-button">
            Sign In
            <i class="fa-solid fa-arrow-right"></i>
          </button>
          <p class="register-link">
            Don't have an account?
            <a href="/register">Create an account</a>
          </p>

        </form>

        <div class="login-footer">
          <i class="fa-solid fa-shield-halved"></i>
          Secure access to your personal health data.
        </div>

      </div>
    </section>

    <footer class="page-footer">
      © 2026 HealthTracker. Your health, your journey.
    </footer>

  </div>
</template>

<script>
app.component('home-page', {
  template: '#home-page',

  data() {
    return {
      email: '',
      password: ''
    }
  },

  methods: {
    async handleLogin() {
      try {
        const response = await fetch('/api/auth/login', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({
            email: this.email,
            password: this.password
          })
        });

        const result = await response.json();

        if (!response.ok) {
          alert(result.message || 'Login failed.');
          return;
        }

        window.location.href = result.redirectUrl;

      } catch (error) {
        alert('Unable to connect to the server.');
      }
    }
  }
});
</script>

<style>
.home-page {
  min-height: 100vh;
  background: #f7faf7;
  color: #263d2e;
  font-family: Arial, sans-serif;
}

.hero-header,
.hero-section {
  background: #eaf3e9;
}

.hero-header {
  padding: 25px 0;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #28613c;
  font-size: 24px;
  font-weight: bold;
}

.brand i {
  font-size: 28px;
}

.header-tagline {
  color: #55745d;
  font-size: 11px;
  letter-spacing: 2px;
}

.hero-section {
  padding: 45px 0 65px;
}

.hero-content {
  padding: 35px;
}

.welcome-label {
  color: #4d895d;
  font-size: 12px;
  font-weight: bold;
  letter-spacing: 2px;
}

.hero-content h1 {
  margin: 22px 0;
  color: #245438;
  font-size: clamp(38px, 5vw, 58px);
  font-weight: 800;
}

.hero-content h1 span {
  display: block;
  color: #4c9b65;
}

.hero-description {
  max-width: 430px;
  color: #627568;
  font-size: 17px;
  line-height: 1.7;
}

.hero-image {
  padding: 25px;
}

.hero-image img {
  width: 100%;
  height: 330px;
  object-fit: cover;
  border-radius: 22px;
}

.features {
  display: flex;
  gap: 35px;
  margin-top: 40px;
}

.feature {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #28613c;
  font-weight: 600;
}

.feature i {
  font-size: 25px;
}

.login-section {
  display: flex;
  justify-content: center;
  padding: 70px 20px;
}

.login-card {
  width: 100%;
  max-width: 440px;
  padding: 40px;
  background: white;
  border-radius: 18px;
  box-shadow: 0 8px 35px rgba(0,0,0,0.06);
}

.login-heading {
  text-align: center;
  margin-bottom: 30px;
}

.login-heading h2 {
  color: #245438;
  font-weight: 700;
}

.login-heading p {
  color: #87958a;
}

.form-group {
  margin-bottom: 22px;
}

.form-group label {
  display: block;
  margin-bottom: 9px;
  font-weight: 600;
}

.form-control {
  min-height: 48px;
  border: 1px solid #dce7dc;
  border-radius: 9px;
}

.form-control:focus {
  border-color: #4c9b65;
  box-shadow: 0 0 0 3px rgba(76,155,101,0.12);
}

.login-button {
  width: 100%;
  min-height: 50px;
  border: none;
  border-radius: 9px;
  background: #398653;
  color: white;
  font-weight: 600;
}

.login-button:hover {
  background: #28613c;
}

.login-button i {
  margin-left: 8px;
}

.login-footer {
  margin-top: 25px;
  color: #89978c;
  text-align: center;
  font-size: 12px;
}

.page-footer {
  padding: 25px;
  color: #87958a;
  text-align: center;
  font-size: 12px;
}

@media (max-width: 768px) {
  .header-tagline {
    display: none;
  }

  .hero-content {
    padding: 20px 10px;
  }

  .hero-image img {
    height: 230px;
  }

  .features {
    justify-content: space-around;
    gap: 10px;
  }

  .login-card {
    padding: 28px 22px;
  }
}
</style>
