use std::{fs, path::Path};

fn main() {
    // Tauri bundle.resources 只能打包项目内文件，所以编译时把 jar 拉进来——全自动，无需手动操作
    let src = Path::new("../../backend/target/dsp-backend-1.0.0.jar");
    if src.exists() {
        fs::create_dir_all("resources").ok();
        fs::copy(src, "resources/dsp-backend-1.0.0.jar").ok();
    } else {
        println!(
            "cargo:warning=Jar not found, build it first: cd backend && mvn package -DskipTests"
        );
    }
    tauri_build::build()
}
