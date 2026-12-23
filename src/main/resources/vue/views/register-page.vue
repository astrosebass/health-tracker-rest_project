<template id="register-page">
  <div class="register-container">
    <div class="register-card">

      <h1>Create an account</h1>
      <p class="register-subtitle">
        Join Health Tracker and start managing your health activities.
      </p>

      <form @submit.prevent="handleRegister">

        <div class="form-group">
          <label for="name">Full name</label>
          <input
              id="name"
              type="text"
              v-model="name"
              placeholder="Enter your full name"
              autocomplete="name"
              required
          >
        </div>

        <div class="form-group">
          <label for="email">Email address</label>
          <input
              id="email"
              type="email"
              v-model="email"
              placeholder="Enter your email"
              autocomplete="email"
              required
          >
        </div>

        <div class="form-group">
          <label for="password">Password</label>
          <input
              id="password"
              type="password"
              v-model="password"
              placeholder="Create a password"
              autocomplete="new-password"
              required
          >
        </div>

        <div class="form-group">
          <label for="confirm-password">Confirm password</label>
          <input
              id="confirm-password"
              type="password"
              v-model="confirmPassword"
              placeholder="Confirm your password"
              autocomplete="new-password"
              required
          >
        </div>

        <p v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </p>

        <button type="submit" class="register-button">
          Create account
        </button>

      </form>

      <p class="login-link">
        Already have an account?
        <a href="/">Log in</a>
      </p>

    </div>
  </div>
</template>

<script>
app.component('register-page', {
  template: '#register-page',

  data() {
    return {
      name: '',
      email: '',
      password: '',
      confirmPassword: '',
      errorMessage: ''
    };
  },

  methods: {
    async handleRegister() {
      this.errorMessage = '';

      if (this.password !== this.confirmPassword) {
        this.errorMessage = 'Passwords do not match.';
        return;
      }

      try {
        const response = await fetch('/api/auth/register', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({
            name: this.name,
            email: this.email,
            password: this.password
          })
        });

        const result = await response.json();

        if (!response.ok) {
          this.errorMessage = result.message || 'Registration failed.';
          return;
        }

        window.location.href = '/';

      } catch (error) {
        this.errorMessage = 'Unable to connect to the server.';
      }
    }
  }
});
</script>

<style>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f8f6;
  padding: 30px 15px;
}

.register-card {
  width: 100%;
  max-width: 450px;
  background: white;
  padding: 40px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.register-card h1 {
  text-align: center;
  color: #198754;
  margin-bottom: 10px;
}

.register-subtitle {
  text-align: center;
  color: #666;
  margin-bottom: 30px;
  font-size: 14px;
}

.form-group {
  margin-bottom: 18px;
}

.form-group label {
  display: block;
  margin-bottom: 7px;
  font-weight: 600;
  font-size: 14px;
}

.form-group input {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  box-sizing: border-box;
  font-size: 14px;
}

.form-group input:focus {
  outline: none;
  border-color: #198754;
}

.register-button {
  width: 100%;
  padding: 13px;
  background: #198754;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
}

.register-button:hover {
  background: #157347;
}

.login-link {
  text-align: center;
  margin-top: 22px;
  font-size: 14px;
  color: #666;
}

.login-link a {
  color: #198754;
  font-weight: 600;
  text-decoration: none;
}

.login-link a:hover {
  text-decoration: underline;
}

.error-message {
  color: #dc3545;
  font-size: 14px;
  margin-bottom: 15px;
}
</style>