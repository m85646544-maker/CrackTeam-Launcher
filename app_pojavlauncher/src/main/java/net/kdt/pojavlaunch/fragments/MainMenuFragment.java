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
        deviceInfo.setText(String.format(Locale.US,
                "RAM  %d/%d MB    •    CPU  %d çekirdek\n%s %s    •    FPS BOOST  %s",
                usedRam, totalRam, cores, Build.MANUFACTURER, Build.MODEL, boost));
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
