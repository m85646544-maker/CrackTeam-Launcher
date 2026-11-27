# CrackTeam Launcher dış kaynak notu

- Kullanıcının paylaştığı bağlantı `https://share.google/aS3aWWTZkqfCQJIKh` Modrinth ana sayfasına yönleniyor.
- Modrinth ana sayfası: https://modrinth.com/
- Resmi Modrinth API tabanı, mevcut Pojav kaynak kodundaki `ModrinthApi.java` içinde `https://api.modrinth.com/v2` olarak kullanılıyor.
- Modrinth içerik türleri: Mods, Resource Packs, Data Packs, Shaders, Modpacks, Plugins.
- Entegrasyon hedefi: seçili Minecraft sürümü ve mod loader ile uyumlu modları listelemek; kullanıcı seçince resmi dosya URL'sini indirip seçili profilin `mods` klasörüne kaydetmek.

## Yeni renderer/runtime kaynakları

Kullanıcının sağladığı CrackTeam logo görseli `/home/ubuntu/upload/1795799914084.jpg` yolundadır ve proje branding varlığı olarak kullanılacaktır.

MobileGlues resmi kaynak deposu: https://github.com/MobileGL-Dev/MobileGlues-release . Resmi V2.0.0 APK release asseti: https://github.com/MobileGL-Dev/MobileGlues-release/releases/download/V2.0.0/MobileGlues_2.0.0.apk . Resmi APK içinde arm64-v8a, armeabi-v7a, x86 ve x86_64 için `libmobileglues.so` ve `libmobileglues_info_getter.so` bulunur. İndirilen resmi APK SHA-256 değeri `a7e1eb29731fdece7ab3af7fb00692b856f1808a7544436e7b3eb6c08355581a` olarak doğrulanmıştır.

Java runtime kaynağı olarak resmi PojavLauncher release APK’sı kullanıldı: https://github.com/PojavLauncherTeam/PojavLauncher/releases/download/gladiolus/PojavLauncher.apk . Bu APK içinde `assets/components/jre`, `assets/components/jre-new` ve `assets/components/jre-21` asset paketleri bulunur. Java 25 için resmi Android runtime asseti bu çalışma kapsamında doğrulanmadı; bu nedenle sahte Java 25 paketi eklenmedi.
