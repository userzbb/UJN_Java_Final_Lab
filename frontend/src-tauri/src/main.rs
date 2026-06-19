// Prevents additional console window on Windows in release, DO NOT REMOVE!!
#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

use std::process::Command;

fn main() {
    // 启动 Spring Boot 后端 (Sidecar)
    let exe_dir = std::env::current_exe()
        .ok()
        .and_then(|p| p.parent().map(|d| d.to_path_buf()))
        .unwrap_or_default();

    // 按优先级找 jar: resources/ (安装后) → 反推 (直接双击 target/release/exe)
    let jar_paths: &[&str] = if cfg!(debug_assertions) {
        &["../../backend/target/dsp-backend-1.0.0.jar"]
    } else {
        &[
            "resources/dsp-backend-1.0.0.jar",
            "../../../../backend/target/dsp-backend-1.0.0.jar",
        ]
    };

    // 用纯相对路径(正斜杠)避免 Windows 反斜杠转义问题
    let jar = jar_paths.iter()
        .find(|p| exe_dir.join(p).exists())
        .copied()
        .unwrap_or(jar_paths[jar_paths.len() - 1]);

    let _backend = Command::new("javaw")
        .current_dir(&exe_dir)
        .args(["-jar", jar, "--spring.profiles.active=prod"])
        .spawn()
        .ok();

    // 启动 Tauri 应用
    tauri::Builder::default()
        .run(tauri::generate_context!())
        .expect("error while running tauri application");
}
