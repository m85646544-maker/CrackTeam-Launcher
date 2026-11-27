package net.kdt.pojavlaunch.fragments;

import static net.kdt.pojavlaunch.Tools.openPath;
import static net.kdt.pojavlaunch.Tools.shareLog;

import android.content.Intent;
import android.os.Bundle;
import android.os.Build;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.kdt.mcgui.mcVersionSpinner;

import net.kdt.pojavlaunch.CustomControlsActivity;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.extra.ExtraConstants;
import net.kdt.pojavlaunch.extra.ExtraCore;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import net.kdt.pojavlaunch.progresskeeper.ProgressKeeper;
import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;
import net.kdt.pojavlaunch.value.launcherprofiles.MinecraftProfile;
import net.kdt.pojavlaunch.utils.GLInfoUtils;

import java.io.File;
import java.util.Locale;

public class MainMenuFragment extends Fragment {
    public static final String TAG = "MainMenuFragment";

    private mcVersionSpinner mVersionSpinner;

    public MainMenuFragment(){
        super(R.layout.fragment_launcher);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Button mNewsButton = view.findViewById(R.id.news_button);
        Button mDiscordButton = view.findViewById(R.id.discord_button);
        Button mCustomControlButton = view.findViewById(R.id.custom_control_button);
        Button mInstallJarButton = view.findViewById(R.id.install_jar_button);
        Button mDownloadModButton = view.findViewById(R.id.download_mod_button);
        Button mDownloadShaderButton = view.findViewById(R.id.download_shader_button);
        Button mSmartSettingsButton = view.findViewById(R.id.smart_settings_button);
        Button mQuickSettingsButton = view.findViewById(R.id.quick_settings_button);
        Button mShareLogsButton = view.findViewById(R.id.share_logs_button);
        Button mOpenDirectoryButton = view.findViewById(R.id.open_files_button);

        ImageButton mEditProfileButton = view.findViewById(R.id.edit_profile_button);
        Button mPlayButton = view.findViewById(R.id.play_button);
        mVersionSpinner = view.findViewById(R.id.mc_version_spinner);
        updateDeviceInfo(view);

        mNewsButton.setOnClickListener(v -> Tools.openURL(requireActivity(), Tools.URL_HOME));
        mDiscordButton.setOnClickListener(v -> Tools.openURL(requireActivity(), getString(R.string.discord_invite)));
        mCustomControlButton.setOnClickListener(v -> startActivity(new Intent(requireContext(), CustomControlsActivity.class)));
        mInstallJarButton.setOnClickListener(v -> runInstallerWithConfirmation(false));
        mInstallJarButton.setOnLongClickListener(v->{
            runInstallerWithConfirmation(true);
            return true;
        });
        mDownloadModButton.setOnClickListener(v ->
                Tools.swapFragment(requireActivity(), SearchModFragment.class, SearchModFragment.TAG, null));
        mDownloadShaderButton.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putBoolean("shader_mode", true);
            Tools.swapFragment(requireActivity(), SearchModFragment.class, SearchModFragment.TAG, args);
        });
        mSmartSettingsButton.setOnClickListener(v -> {
            if (LauncherPreferences.PREF_SMART_SETTINGS) {
                LauncherPreferences.PREF_SMART_SETTINGS = false;
                LauncherPreferences.DEFAULT_PREF.edit().putBoolean("smart_settings", false).apply();
                Toast.makeText(requireContext(), "Akıllı Ayar kapatıldı; mevcut renderer korunuyor.", Toast.LENGTH_LONG).show();
            } else applySmartSettings();
        });
        mQuickSettingsButton.setOnClickListener(v -> showQuickSettings());
        mEditProfileButton.setOnClickListener(v -> mVersionSpinner.openProfileEditor(requireActivity()));

        mPlayButton.setOnClickListener(v -> ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true));

        mShareLogsButton.setOnClickListener((v) -> shareLog(requireContext()));

        mOpenDirectoryButton.setOnClickListener((v)-> {
            Tools.switchDemo(Tools.isDemoProfile(v.getContext())); // avoid switching accounts being able to access
            if(Tools.isDemoProfile(v.getContext())){
                Toast.makeText(v.getContext(), R.string.toast_not_available_demo, Toast.LENGTH_LONG).show();
                return;
            }

            openPath(v.getContext(), getCurrentProfileDirectory(), false);
        });


        mNewsButton.setOnLongClickListener((v)->{
            Tools.swapFragment(requireActivity(), GamepadMapperFragment.class, GamepadMapperFragment.TAG, null);
            return true;
        });
    }

    private File getCurrentProfileDirectory() {
        String currentProfile = LauncherPreferences.DEFAULT_PREF.getString(LauncherPreferences.PREF_KEY_CURRENT_PROFILE, null);
        if(!Tools.isValidString(currentProfile)) return new File(Tools.DIR_GAME_NEW);
        LauncherProfiles.load();
        MinecraftProfile profileObject = LauncherProfiles.mainProfileJson.profiles.get(currentProfile);
        if(profileObject == null) return new File(Tools.DIR_GAME_NEW);
        return Tools.getGameDirPath(profileObject);
    }

    @Override
    public void onResume() {
        super.onResume();
        mVersionSpinner.reloadProfiles();
        updateDeviceInfo(getView());
    }

    private void updateDeviceInfo(View root) {
        if (root == null) return;
        TextView deviceInfo = root.findViewById(R.id.device_info_text);
        if (deviceInfo == null) return;
        int totalRam = Tools.getTotalDeviceMemory(requireContext());
        int freeRam = Tools.getFreeDeviceMemory(requireContext());
        int usedRam = Math.max(0, totalRam - freeRam);
        int cores = Runtime.getRuntime().availableProcessors();
        String boost = LauncherPreferences.PREF_FPS_BOOST ? "ON" : "OFF";
        GLInfoUtils.GLInfo gpu = GLInfoUtils.getGlInfo();
        deviceInfo.setText(String.format(Locale.US,
                "RAM  %d/%d MB    •    CPU  %d çekirdek\n%s %s    •    FPS BOOST  %s",
                usedRam, totalRam, cores, Build.MANUFACTURER, Build.MODEL, boost));
        TextView ramMetric = root.findViewById(R.id.ram_metric_text);
        TextView cpuMetric = root.findViewById(R.id.cpu_metric_text);
        TextView gpuMetric = root.findViewById(R.id.gpu_metric_text);
        TextView dashboardStatus = root.findViewById(R.id.dashboard_status_text);
        if (ramMetric != null) ramMetric.setText(String.format(Locale.US, "RAM\n%d/%d MB", usedRam, totalRam));
        if (cpuMetric != null) cpuMetric.setText(String.format(Locale.US, "CPU\n%d çekirdek", cores));
        if (gpuMetric != null) gpuMetric.setText(String.format(Locale.US, "GPU\n%s", shortGpuName(gpu.renderer)));
        if (dashboardStatus != null) dashboardStatus.setText(String.format(Locale.US,
                "%s  •  %s  •  Java %s", getString(R.string.crackteam_dashboard_title),
                rendererDisplayName(LauncherPreferences.PREF_RENDERER),
                Tools.isValidString(LauncherPreferences.PREF_DEFAULT_RUNTIME) ? LauncherPreferences.PREF_DEFAULT_RUNTIME : "?") );
    }

    private String shortGpuName(String renderer) {
        if (renderer == null || renderer.length() == 0) return "Bilinmiyor";
        renderer = renderer.replace("ANGLE (", "").replace(")", "");
        return renderer.length() > 16 ? renderer.substring(0, 16) + "…" : renderer;
    }

    private String rendererDisplayName(String renderer) {
        if ("mobileglues".equals(renderer)) return "MobileGlues";
        if ("opengles3_ltw".equals(renderer)) return "LTW";
        if ("opengles2".equals(renderer)) return "Holy GL4ES";
        if ("vulkan_zink".equals(renderer)) return "Zink/Mesa";
        return getString(R.string.crackteam_renderer_unknown);
    }

    private void showQuickSettings() {
        String[] labels = {"FPS Boost", "Sustained Performance", "Alternatif yüzey", "VSync"};
        boolean[] checked = {LauncherPreferences.PREF_FPS_BOOST, LauncherPreferences.PREF_SUSTAINED_PERFORMANCE,
                LauncherPreferences.PREF_USE_ALTERNATE_SURFACE, LauncherPreferences.PREF_FORCE_VSYNC};
        new AlertDialog.Builder(requireContext()).setTitle(R.string.crackteam_quick_settings)
                .setMultiChoiceItems(labels, checked, (dialog, which, isChecked) -> checked[which] = isChecked)
                .setPositiveButton("Uygula", (dialog, which) -> {
                    LauncherPreferences.PREF_FPS_BOOST = checked[0];
                    LauncherPreferences.PREF_SUSTAINED_PERFORMANCE = checked[1];
                    LauncherPreferences.PREF_USE_ALTERNATE_SURFACE = checked[2];
                    LauncherPreferences.PREF_FORCE_VSYNC = checked[3];
                    LauncherPreferences.DEFAULT_PREF.edit().putBoolean("fps_boost", checked[0])
                            .putBoolean("sustainedPerformance", checked[1]).putBoolean("alternate_surface", checked[2])
                            .putBoolean("force_vsync", checked[3]).apply();
                    updateDeviceInfo(getView());
                    Toast.makeText(requireContext(), "Performans ayarları uygulandı.", Toast.LENGTH_SHORT).show();
                }).setNegativeButton(android.R.string.cancel, null).show();
    }

    private void applySmartSettings() {
        int totalRam = Tools.getTotalDeviceMemory(requireContext());
        int cores = Runtime.getRuntime().availableProcessors();
        GLInfoUtils.GLInfo gpu = GLInfoUtils.getGlInfo();
        String renderer = (totalRam <= 3072 || cores <= 4) ? "opengles2" :
                (gpu.glesMajorVersion >= 3 ? "mobileglues" : "opengles2");
        if (gpu.renderer.toLowerCase(Locale.ROOT).contains("mali") && gpu.glesMajorVersion < 3) renderer = "opengles2";
        LauncherPreferences.PREF_SMART_SETTINGS = true;
        LauncherPreferences.PREF_FPS_BOOST = true;
        LauncherPreferences.PREF_RENDERER = renderer;
        LauncherPreferences.PREF_SUSTAINED_PERFORMANCE = true;
        LauncherPreferences.PREF_USE_ALTERNATE_SURFACE = true;
        LauncherPreferences.PREF_FORCE_VSYNC = false;
        LauncherPreferences.DEFAULT_PREF.edit().putBoolean("smart_settings", true).putBoolean("fps_boost", true)
                .putString("renderer", renderer).putBoolean("sustainedPerformance", true)
                .putBoolean("alternate_surface", true).putBoolean("force_vsync", false).apply();
        String device = Build.MANUFACTURER + " " + Build.MODEL;
        new AlertDialog.Builder(requireContext()).setTitle(R.string.crackteam_smart_settings)
                .setMessage(String.format(Locale.US, "%s\nRAM: %d MB\nCPU: %d çekirdek\nGPU: %s\nGLES: %d\n\nÖnerilen renderer: %s\nFPS Boost, alternatif yüzey ve sustained performance etkinleştirildi.",
                        device, totalRam, cores, gpu.renderer, gpu.glesMajorVersion, renderer))
                .setPositiveButton(android.R.string.ok, null).show();
    }

    private void runInstallerWithConfirmation(boolean isCustomArgs) {
        // avoid using custom installers to install a version
        if(Tools.isLocalProfile(requireContext()) || Tools.isDemoProfile(requireContext())){
            Toast.makeText(requireContext(), R.string.toast_not_available_demo, Toast.LENGTH_LONG).show();
            return;
        }

        if (ProgressKeeper.getTaskCount() == 0)
            Tools.installMod(requireActivity(), isCustomArgs);
        else
            Toast.makeText(requireContext(), R.string.tasks_ongoing, Toast.LENGTH_LONG).show();
    }
}
