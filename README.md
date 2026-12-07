# KabarKini

Aplikasi berita Android (Capstone Android Developer Expert) yang memakai [NewsAPI](https://newsapi.org).

## Fitur
| Fitur | Keterangan |
|---|---|
| **Beranda (list)** | Berita utama per kategori (chip), pull-to-refresh, cache offline (Room) |
| **Detail** | Gambar, sumber, penulis, tanggal, isi; tombol favorit, bagikan, buka di browser |
| **Favorit** (dynamic feature) | Daftar favorit dari Room, geser untuk hapus + Urungkan |
| **Cari** (tambahan) | Pencarian real-time dengan `debounce` + `flatMapLatest` |
| **Pengaturan** (tambahan) | Tema Sistem / Terang / Gelap (DataStore, langsung diterapkan) |

## Struktur Module
```
:app       -> application, presentation (Home, Search, Detail, Settings), nav graph
:core      -> Android library: data, domain, shared presentation (adapter, ArticleUi), DI
:favorite  -> dynamic feature: FavoriteFragment + FavoriteViewModel + Koin module sendiri
```
Dependensi: `favorite -> app -> core`. Domain tidak bergantung pada data maupun Android framework.

## Clean Architecture & 3 model
| Layer | Model |
|---|---|
| Data | `ArticleResponse` (Retrofit), `HeadlineEntity` & `FavoriteEntity` (Room) |
| Domain | `Article`, `NewsCategory`, `ThemeMode`, `Resource` |
| Presentation | `ArticleUi` (Parcelable, tanggal sudah diformat) |

Mapper: `core/utils/DataMapper` (data <-> domain) dan `core/presentation/model/ArticleUiMapper` (domain <-> presentation).
Strategi offline-first ditulis langsung di `NewsRepository.getHeadlines()` dengan operator Flow (`flow`, `first`, `emitAll`) — tanpa kelas `NetworkBoundResource`.
Repository diakses lewat interface (`INewsRepository`, `ISettingRepository`) dan use case (`NewsUseCase`, `SettingUseCase`).

## Dependency Injection (Koin) & scope
- `single` -> Room DB, DAO, DataStore, OkHttp, Retrofit, data source, repository
- `factory` -> use case (stateless)
- `viewModel` -> semua ViewModel
- Module `favoriteModule` dimuat sekali via `loadKoinModules` saat fitur Favorit dibuka.

## Reactive Programming (Kotlin Flow)
- Network: `RemoteDataSource` mengembalikan `Flow<ApiResponse<…>>`
- Database: DAO Room mengembalikan `Flow`, digabung dengan data network di `NewsRepository`
- UI: `StateFlow` + `repeatOnLifecycle`, `combine`/`flatMapLatest` untuk kategori & refresh,
  `debounce`/`distinctUntilChanged` untuk pencarian, `Channel` untuk event sekali jalan, tema via `Flow` DataStore.

## Navigasi
Jetpack Navigation Component dengan `DynamicNavHostFragment`; destinasi Favorit berasal dari module
`favorite` (`app:moduleName="favorite"`) dan menavigasi kembali ke `DetailFragment` di module app.

## Continuous Integration (GitHub Actions)
Workflow: `.github/workflows/android-ci.yml`, berjalan pada setiap push/PR ke `main`.

| Job | Isi |
|---|---|
| Code style | `ktlintCheck` (plugin `org.jlleitschuh.gradle.ktlint`, aturan di `.editorconfig`) |
| Unit test & coverage | `testDebugUnitTest` + `createDebugUnitTestCoverageReport` (JaCoCo), ringkasan coverage tampil di summary job |
| Android Lint | `lintDebug` (setara Inspect Code untuk Android) |
| Vulnerability scan | `mobsfscan` (SAST Android) -> tab Security, `dependency-review` pada PR, dependency graph + Dependabot |
| Build APK (terakhir) | `assembleDebug assembleRelease`, APK & `mapping.txt` diunggah sebagai artifact |

## Performa
- **LeakCanary** (`debugImplementation`) — tidak ada objek tertahan setelah navigasi berulang ke semua layar.
- Binding di-`null`-kan dan adapter dilepas di `onDestroyView`, observer memakai `repeatOnLifecycle`.
- Android Lint: 0 error, tidak ada isu kategori *Performance*.

## Security
| Teknik | Lokasi |
|---|---|
| Obfuscation R8/ProGuard (`isMinifyEnabled = true` pada variant debug & release) | Module app: `app/build.gradle.kts` (+ `isShrinkResources` di release), `app/proguard-rules.pro`; module core: `core/build.gradle.kts`, `core/proguard-rules.pro`, `core/consumer-rules.pro`; module favorite: `favorite/proguard-rules.pro` |
| Enkripsi database (SQLCipher) | `core/.../core/di/CoreModule.kt` (`SupportOpenHelperFactory`), database `kabarkini_secure.db` |
| Passphrase dilindungi Android Keystore (AES-256-GCM) | `core/.../core/data/source/local/security/DatabasePassphrase.kt` |
| Certificate pinning (OkHttp) | `core/.../core/data/source/remote/security/CertificatePins.kt`, dipasang di `CoreModule.kt` |
| Certificate pinning + blokir cleartext (Network Security Config) | `app/src/main/res/xml/network_security_config.xml` |
| Backup data dimatikan | `AndroidManifest.xml` (`allowBackup=false`), `res/xml/data_extraction_rules.xml` |
| Log HTTP hanya di debug, header API key disamarkan, `Log.v/d/i` dihapus di release | `CoreModule.kt`, `app/proguard-rules.pro` |

## Menjalankan
1. Buka folder ini di Android Studio (AGP 9.2.1, Gradle 9.4.1, compileSdk 36.1).
2. Tambahkan API key NewsAPI ke `local.properties` (file ini tidak di-commit):
   `NEWS_API_KEY=<api_key_kamu>`. Di CI, key dibaca dari GitHub Secret `NEWS_API_KEY`.
3. Run konfigurasi `app` (Android Studio otomatis menyertakan module `favorite`).
4. Perintah verifikasi: `./gradlew ktlintCheck testDebugUnitTest lintDebug assembleDebug assembleRelease`

> Catatan: paket gratis NewsAPI dibatasi 100 request/hari.
