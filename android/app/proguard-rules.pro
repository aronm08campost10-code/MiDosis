# Keep model classes and ViewModel constructors intact
-keepclassmembers class com.midosis.app.ui.viewmodel.MiDosisViewModel {
    public <init>(android.app.Application);
}
