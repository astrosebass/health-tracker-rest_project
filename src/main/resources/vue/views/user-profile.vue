<template id="user-profile">
  <app-layout>
    <div v-if="noUserFound">
      <p> We're sorry, we were not able to retrieve this user.</p>
      <p> View <a :href="'/users'">all users</a>.</p>
    </div>
    <div class="card bg-light mb-3" v-if="!noUserFound">
      <div class="card-header">
        <div class="row">
          <div class="col-6"> User Profile </div>
          <div class="col text-end">
            <button rel="tooltip" title="Update"
                    class="btn btn-info btn-simple btn-link"
                    @click="updateUser()">
              <i class="far fa-save" aria-hidden="true"></i>
            </button>
            <button rel="tooltip" title="Delete"
                    class="btn btn-info btn-simple btn-link"
                    @click="deleteUser()">
              <i class="fas fa-trash" aria-hidden="true"></i>
            </button>
          </div>
        </div>
      </div>
      <div class="card-body">
        <form>
          <div class="input-group mb-3">
            <div class="input-group-prepend">
              <span class="input-group-text" id="input-user-id">User ID</span>
            </div>
            <input type="text" class="form-control" :value="user.id" readonly>
          </div>
          <div class="input-group mb-3">
            <div class="input-group-prepend">
              <span class="input-group-text" id="input-user-created-at">Created At</span>
            </div>
            <input type="text" class="form-control" :value="user.createdAt ? new Date(user.createdAt).toLocaleDateString('en-GB') : ''" readonly>
          </div>
          <div class="input-group mb-3">
            <div class="input-group-prepend">
              <span class="input-group-text" id="input-user-name">Name</span>
            </div>
            <input type="text" class="form-control" v-model="user.name" name="name" placeholder="Name"/>
          </div>
          <div class="input-group mb-3">
            <div class="input-group-prepend">
              <span class="input-group-text" id="input-user-email">Email</span>
            </div>
            <input type="email" class="form-control" v-model="user.email" name="email" placeholder="Email"/>
          </div>
          <div class="input-group mb-3">
            <div class="input-group-prepend">
              <span class="input-group-text" id="input-user-target">Target(kcal)</span>
            </div>
            <input type="number" class="form-control" v-model.number="user.caloriesTarget" min="Target(kcal)" placeholder="Target(kcal)"/>
          </div>
        </form>
      </div>
      <div class="card-footer text-left">

        <p v-if="activities.length === 0">
          No activities yet...
        </p>

        <div v-if="activities.length > 0">

          <label>Select a date:</label>

          <input
              type="date"
              class="form-control mb-3"
              v-model="selectedDate"
          />
          <div v-if="selectedDate" class="row align-items-center my-4">

            <!-- LEFT: CALORIE GAUGE -->
            <div class="col-md-6 text-center">

              <h5>Daily Calorie Goal</h5>

              <svg viewBox="0 0 320 190"
                   style="width: 100%; max-width: 400px;">

                <!-- Background gauge -->
                <path
                    d="M 40 145 A 120 120 0 0 1 280 145"
                    fill="none"
                    stroke="#e0e0e0"
                    stroke-width="22"
                    stroke-linecap="round"
                />

                <!-- Progress gauge -->
                <path
                    d="M 40 145 A 120 120 0 0 1 280 145"
                    fill="none"
                    stroke="#75c96b"
                    stroke-width="22"
                    stroke-linecap="round"
                    :stroke-dasharray="(Math.PI * 120 * gaugePercentage / 100) + ' ' + (Math.PI * 120)"
                />

                <!-- Needle -->
                <line
                    x1="160"
                    y1="145"
                    :x2="needleX"
                    :y2="needleY"
                    stroke="#222"
                    stroke-width="4"
                    stroke-linecap="round"
                />

                <circle cx="160" cy="145" r="8" fill="#222"/>

                <!-- Percentage -->
                <text x="160" y="180"
                      text-anchor="middle"
                      font-size="22"
                      font-weight="bold"
                      fill="currentColor">
                  {{ caloriePercentage.toFixed(1) }}%
                </text>

                <text x="35" y="165" font-size="11" fill="currentColor">0%</text>
                <text x="160" y="18" font-size="11"
                      text-anchor="middle" fill="currentColor">50%</text>
                <text x="265" y="165" font-size="11" fill="currentColor">100%</text>

              </svg>

              <p>
                <strong>{{ totalCalories }} kcal</strong>
                consumed out of {{ user.caloriesTarget.toLocaleString() }} kcal
              </p>

            </div>

            <!-- RIGHT: DAILY STATISTICS -->
            <div class="col-md-6">

              <!-- Calories card -->
              <div class="card bg-light mb-3">
                <div class="card-body d-flex align-items-center">

                  <i class="fas fa-fire fa-2x mr-3"
                     style="color: #75c96b;"></i>

                  <div>
                    <h6 class="mb-1">Calories burned</h6>

                    <h3 class="mb-0" style="color: #75c96b;">
                      {{ totalCalories }} kcal
                    </h3>

                    <small class="text-muted">
                      {{ caloriePercentage.toFixed(1) }}% of daily goal
                    </small>
                  </div>

                </div>
              </div>

              <!-- Activity duration card -->
              <div class="card bg-light mb-3">
                <div class="card-body d-flex align-items-center">

                  <i class="fas fa-clock fa-2x mr-3"
                     style="color: #4285d4;"></i>

                  <div>
                    <h6 class="mb-1">Activity duration</h6>

                    <h3 class="mb-0" style="color: #4285d4;">
                      {{ Math.floor(totalDuration / 60) }}h
                      {{ totalDuration % 60 }}m
                    </h3>

                    <small class="text-muted">
                      Total time spent exercising
                    </small>
                  </div>

                </div>
              </div>

            </div>

          </div>
      </div>
        <div class="table-responsive">
          <table class="table table-hover align-middle">
            <thead>
            <tr>
              <th @click="sortBy('description')" role="button">
                Activity <i :class="sortIcon('description')"></i>
              </th>
              <th @click="sortBy('time')" role="button">
                Time <i :class="sortIcon('time')"></i>
              </th>
              <th @click="sortBy('date')" role="button">
                Date <i :class="sortIcon('date')"></i>
              </th>
              <th @click="sortBy('calories')" role="button">
                Calories <i :class="sortIcon('calories')"></i>
              </th>
              <th @click="sortBy('duration')" role="button">
                Duration <i :class="sortIcon('duration')"></i>
              </th>
              <th></th>
            </tr>
            </thead>

            <tbody>
            <tr v-for="activity in sortedActivities" :key="activity.id">
              <td>{{ activity.description }}</td>
              <td>{{ activity.started.split('T')[1].substring(0, 5) }}</td>
              <td>{{ activity.started.split('T')[0] }}</td>
              <td>{{ activity.calories }} kcal</td>
              <td>{{ activity.duration }} min</td>
              <td class="text-end">
                <button
                    rel="tooltip"
                    title="Delete Activity"
                    class="btn btn-info btn-simple btn-link"
                    @click="deleteActivity(activity)">
                  <i class="fas fa-trash" aria-hidden="true"></i>
                </button>
              </td>
            </tr>

            <tr v-if="activities.length === 0">
              <td colspan="6" class="text-center text-muted">
                No activities recorded yet.
              </td>
            </tr>
            </tbody>
          </table>
        </div>
      <div class="col text-end">
        <button rel="tooltip" title="Add"
                class="btn btn-info btn-simple btn-link"
                @click="hideForm =!hideForm">
          <i class="fa fa-plus" aria-hidden="true"></i>
        </button>
      </div>
    <div class="card-body" :class="{ 'd-none': hideForm}">
      <form id ="addActivity">
        <div class="form-group">
          <label>Activity</label>

          <input
              type="text"
              class="form-control"
              v-model="formData.description"
              @input="searchActivities"
              placeholder="Type an activity..."
              autocomplete="off"
          />

          <ul
              v-if="activitySuggestions.length > 0"
              class="list-group"
          >
            <li
                v-for="suggestion in activitySuggestions"
                :key="suggestion.description"
                class="list-group-item list-group-item-action"
                @click="selectActivity(suggestion)"
                style="cursor: pointer;"
            >
              {{ suggestion.description }}
            </li>
          </ul>
        </div>
        <div v-if="calorieSuggestion !== null" class="mt-3">
          <p>
            Estimated calories:
            <strong>{{ calorieSuggestion.toFixed(1) }} kcal/min</strong>
          </p>

          <button
              type="button"
              class="btn btn-success"
              @click="useCalorieSuggestion"
          >
            Use estimate
          </button>

          <button
              type="button"
              class="btn btn-secondary"
              @click="rejectCalorieSuggestion"
          >
            Don't use
          </button>
        </div>
        <div class="input-group mb-3">
          <div class="input-group-prepend">
            <span class="input-group-text" id="input-activity-duration">Duration</span>
          </div>
          <input type="number" class="form-control" v-model="formData.duration" name="duration" placeholder="Duration in minutes"/>
        </div>
        <div class="input-group mb-3">
          <div class="input-group-prepend">
            <span class="input-group-text" id="input-activity-calories">Calories</span>
          </div>
          <input type="number" class="form-control" v-model="formData.calories" name="calories" placeholder="Calories in Kcal"/>
        </div>
        <div class="input-group mb-3">
          <div class="input-group-prepend">
            <span class="input-group-text" id="input-activity-date">Date</span>
          </div>
          <input type="date" class="form-control" v-model="formData.date" name="date" placeholder="DD/MM/YYYY"/>
        </div>
        <div class="input-group mb-3">
          <div class="input-group-prepend">
            <span class="input-group-text" id="input-activity-time">Time</span>
          </div>
          <input type="time" class="form-control" v-model="formData.time" name="time" placeholder="HH:MM:SS"/>
        </div>
        <div class="text-end">
          <button type="button"
                  class="btn btn-primary"
                  @click="addActivity()">
            Add Activity
          </button>
        </div>
      </form>
    </div>

    </div>
  </app-layout>
</template>

<script>
app.component("user-profile", {
  template: "#user-profile",
  data: () => ({
    user:  {
      id: null,
      name: '',
      email: '',
      sortKey: 'date',
      sortDirection: 'desc'
    },
    sortKey: 'date',
    sortDirection: 'desc',
    noUserFound: false,
    activities: [],
    selectedDate: new Date().toLocaleDateString('en-CA'),
    formData: {
      description: "",
      duration: "",
      calories: "",
      date: "",
      time: ""
    },
    hideForm: true,
    activitySuggestions: [],
    calorieSuggestion: null,

  }),
  created: async function () {
    try {
      const pathSegment = window.location.pathname.split('/').pop();

      const userResponse = pathSegment === 'me'
          ? await axios.get('/api/users/me')
          : await axios.get(`/api/users/${pathSegment}`);

      this.user = userResponse.data;

      const activitiesResponse = await axios.get(
          `/api/users/${this.user.id}/activities`
      );

      this.activities = activitiesResponse.data;

    } catch (error) {
      console.error("Error loading user profile:", error);
      this.noUserFound = true;
    }
  },
  computed: {
    filteredActivities: function () {

      if (!this.selectedDate) {
        return this.activities;
      }

      return this.activities.filter(activity => {

        const date = new Date(activity.started);

        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');

        const activityDate = `${year}-${month}-${day}`;

        return activityDate === this.selectedDate;
      });
    },
    totalCalories: function () {
      return this.filteredActivities.reduce(
          (total, activity) => total + Number(activity.calories),
          0
      );
    },

    caloriePercentage: function () {
      const target = Number(this.user.caloriesTarget) || 2000;
      return (this.totalCalories / target) * 100;
    },

    gaugePercentage: function () {
      return Math.min(this.caloriePercentage, 100);
    },
    totalDuration: function () {
      return this.filteredActivities.reduce(
          (total, activity) => total + Number(activity.duration),
          0
      );
    },

    needleX: function () {
      const angle = Math.PI - (this.gaugePercentage / 100) * Math.PI;
      return 160 + 110 * Math.cos(angle);
    },

    needleY: function () {
      const angle = Math.PI - (this.gaugePercentage / 100) * Math.PI;
      return 145 - 110 * Math.sin(angle);
    },
    sortedActivities() {
      return [...this.activities].sort((a, b) => {
        let valueA;
        let valueB;
        let comparison;

        if (this.sortKey === 'date') {
          valueA = new Date(a.started).getTime();
          valueB = new Date(b.started).getTime();
          comparison = valueA - valueB;

        } else if (this.sortKey === 'time') {
          valueA = a.started.split('T')[1];
          valueB = b.started.split('T')[1];
          comparison = valueA.localeCompare(valueB);

        } else if (['calories', 'duration'].includes(this.sortKey)) {
          comparison = Number(a[this.sortKey]) - Number(b[this.sortKey]);

        } else {
          comparison = String(a[this.sortKey] ?? '').localeCompare(
              String(b[this.sortKey] ?? ''),
              undefined,
              { sensitivity: 'base' }
          );
        }

        return this.sortDirection === 'asc'
            ? comparison
            : -comparison;
      });
    }
  },

  methods: {
    updateUser: function () {
      const userId = this.user.id;
      const url = `/api/users/${userId}`;

      axios.patch(url, {
        name: this.user.name,
        email: this.user.email,
        caloriesTarget: this.user.caloriesTarget
      })
          .then(() => {
            alert("User updated!");
          })
          .catch(error => {
            console.error("Error updating user:", error);
            alert("Error while updating user.");
          });
    },
    deleteUser: function () {
      if (confirm("Do you really want to delete?")) {
        const userId = this.user.id;
        const url = `/api/users/${userId}`
        axios.delete(url)
            .then(response => {
              alert("User deleted")
              //display the /users endpoint
              window.location.href = '/';
            })
            .catch(function (error) {
              console.log(error)
            });
      }
    },
    addActivity: function () {

      const userId = this.user.id;
      const url = `/api/activities`;

      const started = new Date(
          `${this.formData.date}T${this.formData.time}`
      ).toISOString();

      const activity = {
        id: 0,
        description: this.formData.description,
        duration: this.formData.duration,
        calories: this.formData.calories,
        started: started,
        userId: Number(userId)
      };

      axios.post(url, activity)
          .then(response => {
            this.activities.push(response.data);
            this.formData = {
              description: "",
              duration: "",
              calories: "",
              date: "",
              time: ""
            };
            this.hideForm = true;
          })
          .catch(error => {
            console.log(error);
            alert("Error while adding activity");
          });
    },
    searchActivities: function () {
      const query = this.formData.description.trim();

      this.calorieSuggestion = null;

      if (query.length === 0) {
        this.activitySuggestions = [];
        return;
      }

      axios.get(`/api/activities/suggestions?query=${encodeURIComponent(query)}`)
          .then(response => {
            this.activitySuggestions = response.data;
          })
          .catch(error => {
            console.log("Error fetching activity suggestions", error);
            this.activitySuggestions = [];
          });
    },

    selectActivity: function (suggestion) {
      this.formData.description = suggestion.description;
      this.calorieSuggestion = suggestion.caloriesPerMinute;
      this.activitySuggestions = [];
    },

    useCalorieSuggestion: function () {
      const duration = Number(this.formData.duration);

      if (!duration || duration <= 0) {
        alert("Please enter the activity duration first.");
        return;
      }

      this.formData.calories = Math.round(
          this.calorieSuggestion * duration
      );

      this.calorieSuggestion = null;
    },

    rejectCalorieSuggestion: function () {
      this.calorieSuggestion = null;
    },
    deleteActivity: function (activity) {
      if (confirm("Do you really want to delete this activity?")) {
        axios.delete(`/api/activities/${activity.id}`)
            .then(() => {
              this.activities = this.activities.filter(
                  item => item.id !== activity.id
              );
            })
            .catch(error => {
              console.error("Error deleting activity:", error);
              alert("Error while deleting activity.");
            });
      }
    },
    sortBy(key) {
      if (this.sortKey === key) {
        this.sortDirection =
            this.sortDirection === 'asc' ? 'desc' : 'asc';
      } else {
        this.sortKey = key;
        this.sortDirection = 'asc';
      }
    },

    sortIcon(key) {
      if (this.sortKey !== key) {
        return 'fas fa-sort text-muted';
      }

      return this.sortDirection === 'asc'
          ? 'fas fa-sort-up'
          : 'fas fa-sort-down';
    },
  }
});
</script>
