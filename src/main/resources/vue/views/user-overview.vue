<template id="user-overview">
  <app-layout>
    <div class="card bg-light mb-3">
      <div class="card-header">
        <div class="row">
          <div class="col-6">
            Users
          </div>
          <div class="col text-end">
            <button rel="tooltip" title="Add"
                    class="btn btn-info btn-simple btn-link"
                    @click="hideForm =!hideForm">
              <i class="fa fa-plus" aria-hidden="true"></i>
            </button>
          </div>
        </div>
      </div>
      <div class="card-body" :class="{ 'd-none': hideForm}">
        <form id="addUser">
          <div class="input-group mb-3">
            <div class="input-group-prepend">
              <span class="input-group-text" id="input-user-name">Name</span>
            </div>
            <input type="text" class="form-control" v-model="formData.name" name="name" placeholder="Name"/>
          </div>
          <div class="input-group mb-3">
            <div class="input-group-prepend">
              <span class="input-group-text" id="input-user-email">Email</span>
            </div>
            <input type="email" class="form-control" v-model="formData.email" name="email" placeholder="Email"/>
          </div>
          <div class="input-group mb-3">
            <div class="input-group-prepend">
              <span class="input-group-text">Password</span>
            </div>
            <input
                type="password"
                class="form-control"
                v-model="formData.password"
                placeholder="Password"
                required
            />
          </div>
          <div class="input-group mb-3">
            <div class="input-group-prepend">
              <span class="input-group-text">Role</span>
            </div>
            <select class="form-select" v-model="formData.role">
              <option value="USER">USER</option>
              <option value="ADMINISTRATOR">ADMINISTRATOR</option>
            </select>
          </div>
        </form>
        <button rel="tooltip" title="Update" class="btn btn-info btn-simple btn-link" @click="addUser()">Add User</button>
      </div>
    </div>
    <div class="table-responsive">
      <table class="table table-hover">
        <thead>
        <tr>
          <th @click="sortBy('id')" role="button">
            ID <i :class="sortIcon('id')"></i>
          </th>
          <th @click="sortBy('name')" role="button">
            Name <i :class="sortIcon('name')"></i>
          </th>

          <th @click="sortBy('email')" role="button">
            Email <i :class="sortIcon('email')"></i>
          </th>

          <th @click="sortBy('role')" role="button">
            Role <i :class="sortIcon('role')"></i>
          </th>
          <th class="text-end">Actions</th>
        </tr>
        </thead>

        <tbody>
        <tr v-for="user in paginatedUsers" :key="user.id">
          <td>{{ user.id }}</td>
          <td>
            <a :href="`/users/${user.id}`">{{ user.name }}</a>
          </td>
          <td>{{ user.email }}</td>
          <td>{{ user.role }}</td>
          <td class="text-end">
            <a :href="`/users/${user.id}`"
               class="btn btn-info btn-simple btn-link"
               title="Edit">
              <i class="fa fa-pencil"></i>
            </a>

            <button
                class="btn btn-info btn-simple btn-link"
                title="Delete"
                @click="deleteUser(user)">
              <i class="fas fa-trash"></i>
            </button>
          </td>
        </tr>

        <tr v-if="sortedUsers.length === 0">
          <td colspan="5" class="text-center text-muted">
            No users found.
          </td>
        </tr>
        </tbody>
      </table>
      <div class="d-flex justify-content-between align-items-center mt-3">

        <button
            class="btn btn-outline-primary"
            @click="previousPage"
            :disabled="currentPage === 1">
          Previous
        </button>

        <span>
        Page {{ currentPage }} of {{ totalPages }}
    </span>

        <button
            class="btn btn-outline-primary"
            @click="nextPage"
            :disabled="currentPage === totalPages">
          Next
        </button>

      </div>
    </div>
  </app-layout>
</template>
<script>
app.component("user-overview", {
  template: "#user-overview",
  data: () => ({
    users: [],
    formData: {
      name: '',
      email: '',
      password: '',
      role: 'USER'
    },
    hideForm :true,
    sortKey: 'id',
    sortDirection: 'asc',
    currentPage: 1,
    pageSize: 25
  }),
  created() {
    this.fetchUsers();
  },
  computed: {
    sortedUsers() {
      return [...this.users].sort((a, b) => {
        const valueA = a[this.sortKey];
        const valueB = b[this.sortKey];

        let comparison;

        if (this.sortKey === 'id') {
          comparison = Number(valueA) - Number(valueB);
        } else {
          comparison = String(valueA ?? '').localeCompare(
              String(valueB ?? ''),
              undefined,
              { sensitivity: 'base' }
          );
        }

        return this.sortDirection === 'asc'
            ? comparison
            : -comparison;
      });
    },
    paginatedUsers() {
      const start = (this.currentPage - 1) * this.pageSize;

      return this.sortedUsers.slice(
          start,
          start + this.pageSize
      );
    },

    totalPages() {
      return Math.max(
          1,
          Math.ceil(this.sortedUsers.length / this.pageSize)
      );
    }
  },

  methods: {
    fetchUsers: function () {
      axios.get("/api/users")
          .then(res => this.users = res.data)
          .catch(() => alert("Error while fetching users"));
    },
    deleteUser: function (user) {
      if (confirm('Are you sure you want to delete this user? This action cannot be undone.')) {
        axios.delete(`/api/users/${user.id}`)
            .then(() => {
              this.users = this.users.filter(
                  item => item.id !== user.id
              );
            })
            .catch(error => {
              console.error("Error deleting user:", error);
              alert("Error while deleting user.");
            });
      }
    },
    addUser: function () {
      axios.post("/api/users", {
        name: this.formData.name,
        email: this.formData.email,
        password: this.formData.password,
        role: this.formData.role
      })
          .then(() => {
            this.fetchUsers();
            this.formData = {
              name: '',
              email: '',
              password: '',
              role: 'USER'
            };
            this.hideForm = true;
          })
          .catch(error => {
            console.error("Error creating user:", error);
            alert("Error while creating user.");
          });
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
    previousPage() {
      if (this.currentPage > 1) {
        this.currentPage--;
      }
    },

    nextPage() {
      if (this.currentPage < this.totalPages) {
        this.currentPage++;
      }
    }
  }
});
</script>
