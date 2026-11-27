package net.kdt.pojavlaunch.modloaders.modpacks.api;


import android.content.Context;

import com.kdt.mcgui.ProgressLayout;

import net.kdt.pojavlaunch.PojavApplication;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.modloaders.modpacks.models.ModDetail;
import net.kdt.pojavlaunch.modloaders.modpacks.models.ModItem;
import net.kdt.pojavlaunch.modloaders.modpacks.models.SearchFilters;
import net.kdt.pojavlaunch.modloaders.modpacks.models.SearchResult;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.Locale;

/**
 *
 */
public interface ModpackApi {

    /**
     * @param searchFilters Filters
     * @param previousPageResult The result from the previous page
     * @return the list of mod items from specified offset
     */
    SearchResult searchMod(SearchFilters searchFilters, SearchResult previousPageResult);

    /**
     * @param searchFilters Filters
     * @return A list of mod items
     */
    default SearchResult searchMod(SearchFilters searchFilters) {
        return searchMod(searchFilters, null);
    }

    /**
     * Fetch the mod details
     * @param item The moditem that was selected
     * @return Detailed data about a mod(pack)
     */
    ModDetail getModDetails(ModItem item);

    /**
     * Download and install the mod(pack)
     * @param modDetail The mod detail data
     * @param selectedVersion The selected version
     */
    default void handleInstallation(Context context, ModDetail modDetail, int selectedVersion) {
        // Doing this here since when starting installation, the progress does not start immediately
        // which may lead to two concurrent installations (very bad)
        ProgressLayout.setProgress(ProgressLayout.INSTALL_MODPACK, 0, R.string.global_waiting);
        PojavApplication.sExecutorService.execute(() -> {
            try {
                if (!modDetail.isModpack) {
                    installFile(context, modDetail, selectedVersion);
                    return;
                }
                ModLoader loaderInfo = installMod(modDetail, selectedVersion);
                if (loaderInfo == null) return;
                loaderInfo.getDownloadTask(new NotificationDownloadListener(context, loaderInfo)).run();
            }catch (IOException e) {
                Tools.showErrorRemote(context, R.string.modpack_install_download_failed, e);
            }
        });
    }

    /** Downloads a single mod jar into the active profile with path and SHA-1 checks. */
    static void installFile(Context context, ModDetail detail, int selectedVersion) throws IOException {
        String urlString = detail.versionUrls[selectedVersion];
        String path = new URL(urlString).getPath();
        String fileName = path.substring(path.lastIndexOf('/') + 1)
                .replaceAll("[^A-Za-z0-9._-]", "_");
        boolean shader = detail.isShader;
        String requiredExtension = shader ? ".zip" : ".jar";
        if (fileName.length() == 0 || !fileName.toLowerCase(Locale.ROOT).endsWith(requiredExtension))
            throw new IOException("Seçilen dosya geçerli bir " + requiredExtension + " değil");
        File targetDir = new File(Tools.getCurrentProfileGameDir(context), shader ? "shaderpacks" : "mods");
        if (!targetDir.mkdirs() && !targetDir.isDirectory()) throw new IOException("Hedef klasör oluşturulamadı");
        File output = new File(targetDir, fileName).getCanonicalFile();
        if (!output.getParentFile().equals(targetDir.getCanonicalFile())) throw new IOException("Güvensiz dosya adı");
        HttpURLConnection connection = (HttpURLConnection) new URL(urlString).openConnection();
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(60000);
        connection.setInstanceFollowRedirects(true);
        MessageDigest digest;
        try { digest = MessageDigest.getInstance("SHA-1"); }
        catch (Exception e) { throw new IOException("SHA-1 kullanılamıyor", e); }
        try (InputStream input = connection.getInputStream(); FileOutputStream outputStream = new FileOutputStream(output)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
                outputStream.write(buffer, 0, read);
            }
        } finally { connection.disconnect(); }
        String expected = detail.versionHashes[selectedVersion];
        if (expected != null && !expected.equalsIgnoreCase(toHex(digest.digest()))) {
            //noinspection ResultOfMethodCallIgnored
            output.delete();
            throw new IOException("Modrinth SHA-1 doğrulaması başarısız");
        }
        Tools.runOnUiThread(() -> android.widget.Toast.makeText(context,
                context.getString(shader ? R.string.crackteam_shader_downloaded : R.string.crackteam_mod_downloaded, fileName),
                android.widget.Toast.LENGTH_LONG).show());
    }

    static String toHex(byte[] bytes) {
        StringBuilder result = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) result.append(String.format(Locale.ROOT, "%02x", value));
        return result.toString();
    }

    /**
     * Install the mod(pack).
     * May require the download of additional files.
     * May requires launching the installation of a modloader
     * @param modDetail The mod detail data
     * @param selectedVersion The selected version
     */
    ModLoader installMod(ModDetail modDetail, int selectedVersion) throws IOException;
}
