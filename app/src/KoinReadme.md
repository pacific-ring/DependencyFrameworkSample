# Koin Complete Reference Guide

## Table of Contents
1. [Core Concepts](#core-concepts)
2. [Setup & Installation](#setup--installation)
3. [Module Declaration](#module-declaration)
4. [Dependency Injection Methods](#dependency-injection-methods)
5. [Scopes](#scopes)
6. [Best Practices](#best-practices)
7. [Common Patterns](#common-patterns)
8. [Testing](#testing)
9. [Quick Reference Examples](#quick-reference-examples)

---

## Core Concepts

### What is Koin?
Koin is a lightweight dependency injection framework for Kotlin. Unlike Dagger, it uses **runtime injection** and doesn't require code generation or annotation processing.

### Key Terms
- **Module**: Container for dependency definitions
- **Definition**: A way to describe how to create an instance (`single`, `factory`, `viewModel`)
- **Qualifier**: Named identifier to distinguish between similar types
- **Scope**: Lifecycle-bound container for instances

---

## Setup & Installation

### Gradle Dependencies (build.gradle.kts)
```kotlin
dependencies {
    // Core Koin
    implementation("io.insert-koin:koin-core:3.5.0")
    
    // Android specific
    implementation("io.insert-koin:koin-android:3.5.0")
    
    // Jetpack Compose
    implementation("io.insert-koin:koin-androidx-compose:3.5.0")
    
    // ViewModel
    implementation("io.insert-koin:koin-androidx-viewmodel:3.5.0")
    
    // Testing
    testImplementation("io.insert-koin:koin-test:3.5.0")
    testImplementation("io.insert-koin:koin-test-junit4:3.5.0")
}
```

### Application Setup
```kotlin
class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger() // Android logging
            androidContext(this@MyApplication) // Android context
            modules(appModule, networkModule, databaseModule)
        }
    }
}
```

---

## Module Declaration

### Basic Module Structure
```kotlin
val appModule = module {
    // Dependencies declared here
}
```

### Types of Definitions

#### 1. `single` - Singleton (One instance)
```kotlin
val appModule = module {
    single { NetworkClient() }
    single { DatabaseHelper(get()) } // get() resolves dependencies
}
```

#### 2. `factory` - New instance every time
```kotlin
val appModule = module {
    factory { UserAdapter() }
    factory { LoginRequest(email = get(), password = get()) }
}
```

#### 3. `viewModel` - Android ViewModel
```kotlin
val viewModelModule = module {
    viewModel { HomeViewModel(get(), get()) }
    viewModel { (userId: String) -> ProfileViewModel(userId, get()) }
}
```

### Named Definitions (Qualifiers)
```kotlin
val networkModule = module {
    single(named("auth")) { OkHttpClient.Builder().build() }
    single(named("api")) { OkHttpClient.Builder().addInterceptor(...).build() }
}

// Usage
class ApiService(
    private val authClient: OkHttpClient = get(named("auth"))
)
```

### Constructor DSL
```kotlin
val module = module {
    singleOf(::UserRepository)
    factoryOf(::UserAdapter)
}
```

---

## Dependency Injection Methods

### 1. Constructor Injection with `get()` (PREFERRED ✅)
```kotlin
class UserRepository(
    private val api: ApiService = get(),
    private val database: Database = get()
) {
    // Use dependencies
}
```

**Why preferred?**
- Dependencies are explicit in constructor
- Easier to test (can pass mocks directly)
- Works without Koin in tests
- Better for pure Kotlin modules

### 2. Property Injection with `by inject()`
```kotlin
class MyActivity : AppCompatActivity() {
    private val viewModel: HomeViewModel by inject()
    private val analytics: Analytics by inject()
}
```

**When to use?**
- Android components (Activity, Fragment, Service)
- When constructor injection isn't possible
- Lazy initialization needed

### 3. Direct Retrieval with KoinComponent
```kotlin
class MyClass : KoinComponent {
    private val repository: UserRepository = get()
}
```

**Avoid when possible** - breaks testability

---

## Scopes

### What are Scopes?
Scopes bind instances to a lifecycle, destroying them when the scope closes.

### Activity/Fragment Scope
```kotlin
val scopeModule = module {
    scope<MyActivity> {
        scoped { UserSession() } // Lives as long as Activity
    }
}

// In Activity
class MyActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val scope = createScope(this)
        val session: UserSession = scope.get()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        closeScope()
    }
}
```

### Custom Scopes
```kotlin
val module = module {
    scope(named("user_session")) {
        scoped { UserData() }
        scoped { UserPreferences(get()) }
    }
}

// Create and close manually
val userScope = getKoin().createScope("user_123", named("user_session"))
val userData = userScope.get<UserData>()
userScope.close() // Clean up when done
```

---

## Best Practices

### 1. ✅ Prefer `get()` over `inject()`
```kotlin
// GOOD ✅
class UserRepository(
    private val api: ApiService = get(),
    private val cache: CacheManager = get()
)

// AVOID ❌ (when constructor injection is possible)
class UserRepository : KoinComponent {
    private val api: ApiService by inject()
    private val cache: CacheManager by inject()
}
```

**Why?**
- Explicit dependencies
- Better testability
- Works in pure Kotlin modules

### 2. ✅ Use Lazy Loading
```kotlin
// Lazy by default with by inject()
private val repository: UserRepository by inject()

// Explicit lazy with get()
private val repository by lazy { get<UserRepository>() }
```

### 3. ✅ Split Modules by Feature/Layer
```kotlin
val networkModule = module { /* network stuff */ }
val databaseModule = module { /* database stuff */ }
val repositoryModule = module { /* repositories */ }
val viewModelModule = module { /* viewmodels */ }

startKoin {
    modules(networkModule, databaseModule, repositoryModule, viewModelModule)
}
```

### 4. ✅ Use Named Qualifiers for Similar Types
```kotlin
val module = module {
    single(named("io")) { Dispatchers.IO }
    single(named("main")) { Dispatchers.Main }
    single(named("default")) { Dispatchers.Default }
}

class Repository(
    private val ioDispatcher: CoroutineDispatcher = get(named("io"))
)
```

### 5. ✅ Avoid Over-Scoping
```kotlin
// GOOD ✅ - Truly singleton data
single { AppConfiguration() }

// BAD ❌ - Should be factory if created frequently
single { UserListAdapter() }
```

### 6. ✅ Use Constructor DSL for Simple Classes
```kotlin
// Concise
val module = module {
    singleOf(::UserRepository)
    factoryOf(::UserAdapter)
}

// Instead of verbose
val module = module {
    single { UserRepository(get()) }
    factory { UserAdapter(get()) }
}
```

### 7. ✅ Parameterized Injection
```kotlin
val module = module {
    viewModel { (userId: String) -> 
        ProfileViewModel(userId, get()) 
    }
}

// Usage in Compose
@Composable
fun ProfileScreen(userId: String) {
    val viewModel: ProfileViewModel = koinViewModel { parametersOf(userId) }
}

// Usage in Activity/Fragment
val viewModel: ProfileViewModel by viewModel { parametersOf(userId) }
```

### 8. ✅ Android Context Injection
```kotlin
val module = module {
    single { 
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "app_db"
        ).build()
    }
    
    single { 
        androidContext().getSharedPreferences("prefs", Context.MODE_PRIVATE)
    }
}
```

---

## Common Patterns

### Repository Pattern
```kotlin
val dataModule = module {
    // Data sources
    single { RemoteDataSource(get()) }
    single { LocalDataSource(get()) }
    
    // Repository
    single { UserRepository(get(), get()) }
}

class UserRepository(
    private val remote: RemoteDataSource = get(),
    private val local: LocalDataSource = get()
) {
    suspend fun getUser(id: String) = remote.fetchUser(id)
}
```

### Network Layer
```kotlin
val networkModule = module {
    // OkHttp
    single {
        OkHttpClient.Builder()
            .addInterceptor(get<AuthInterceptor>())
            .build()
    }
    
    // Retrofit
    single {
        Retrofit.Builder()
            .baseUrl("https://api.example.com")
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    // API Services
    single { get<Retrofit>().create(UserApiService::class.java) }
    single { get<Retrofit>().create(PostApiService::class.java) }
}
```

### Database Layer
```kotlin
val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "app_database"
        ).build()
    }
    
    single { get<AppDatabase>().userDao() }
    single { get<AppDatabase>().postDao() }
}
```

---

## Testing

### Setup Test Module
```kotlin
@Before
fun setup() {
    startKoin {
        modules(testModule)
    }
}

@After
fun tearDown() {
    stopKoin()
}

val testModule = module {
    single<UserRepository> { FakeUserRepository() }
    single<ApiService> { MockApiService() }
}
```

### Testing with Mocks
```kotlin
class UserViewModelTest : KoinTest {
    
    private val mockRepository: UserRepository = mockk()
    
    @Before
    fun setup() {
        startKoin {
            modules(module {
                single { mockRepository }
            })
        }
    }
    
    @Test
    fun `test user loading`() = runTest {
        // Given
        coEvery { mockRepository.getUser("123") } returns User("John")
        
        // When
        val viewModel: UserViewModel by inject()
        viewModel.loadUser("123")
        
        // Then
        assertEquals("John", viewModel.userName.value)
    }
    
    @After
    fun tearDown() {
        stopKoin()
    }
}
```

### Verify Koin Configuration
```kotlin
@Test
fun `verify koin modules`() {
    koinApplication {
        modules(appModule, networkModule)
        checkModules()
    }
}
```

---

## Quick Reference Examples

### Complete Android App Setup
```kotlin
// Application.kt
class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@MyApp)
            modules(
                networkModule,
                databaseModule,
                repositoryModule,
                viewModelModule
            )
        }
    }
}

// NetworkModule.kt
val networkModule = module {
    single { provideOkHttp() }
    single { provideRetrofit(get()) }
    single { provideApiService(get()) }
}

// RepositoryModule.kt
val repositoryModule = module {
    singleOf(::UserRepository)
    singleOf(::PostRepository)
}

// ViewModelModule.kt
val viewModelModule = module {
    viewModel { HomeViewModel(get(), get()) }
    viewModel { (userId: String) -> ProfileViewModel(userId, get()) }
}

// Activity
class HomeActivity : AppCompatActivity() {
    private val viewModel: HomeViewModel by viewModel()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Use viewModel
    }
}

// Repository with get()
class UserRepository(
    private val api: UserApiService = get(),
    private val dao: UserDao = get(),
    private val ioDispatcher: CoroutineDispatcher = get(named("io"))
) {
    suspend fun fetchUser(id: String) = withContext(ioDispatcher) {
        api.getUser(id)
    }
}
```

---

## Cheat Sheet

| Need | Use | Example |
|------|-----|---------|
| Singleton | `single { }` | `single { Database() }` |
| New instance each time | `factory { }` | `factory { Adapter() }` |
| Android ViewModel | `viewModel { }` | `viewModel { MyViewModel(get()) }` |
| Distinguish same types | `named()` | `single(named("auth")) { Client() }` |
| Constructor injection | `get()` | `class Repo(api: Api = get())` |
| Property injection | `by inject()` | `val api: Api by inject()` |
| With parameters | `parametersOf()` | `viewModel { parametersOf(id) }` |
| Android Context | `androidContext()` | `androidContext().getString(...)` |
| Scoped instance | `scope<T> { scoped { } }` | `scope<Activity> { scoped { Session() } }` |

---

## Remember
- **Always prefer `get()` in constructors** over `by inject()` for better testing
- **Use `single` sparingly** - only for true singletons
- **Split modules** by feature or layer
- **Test your Koin configuration** with `checkModules()`
- **Clean up scopes** to prevent memory leaks
- **Lazy load with `by inject()`** in Android components

Happy coding with Koin! 🚀
```
