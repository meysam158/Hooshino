import React, { useEffect, useState } from 'react';
import {
  Download,
  FileCode2,
  FolderTree,
  Terminal,
  Sparkles,
  CheckCircle2,
  AlertTriangle,
  Smartphone,
  BookOpen,
  Layers,
  Send,
} from 'lucide-react';

interface AndroidFileEntry {
  path: string;
  size: number;
  isText: boolean;
}

interface TreeResponse {
  fileCount: number;
  zipSizeBytes: number;
  files: AndroidFileEntry[];
}

const WORLDS = [
  { id: 1, title: 'مبانی هوش مصنوعی', authored: 20, total: 50, emoji: '🌱' },
  { id: 2, title: 'مهندسی پرامپت', authored: 10, total: 50, emoji: '✨' },
  { id: 3, title: 'چت‌جی‌پی‌تی و دستیارهای هوشمند', authored: 10, total: 50, emoji: '💬' },
  { id: 4, title: 'تولید تصویر با هوش مصنوعی', authored: 10, total: 50, emoji: '🎨' },
  { id: 5, title: 'ویدئو و صدای هوشمند', authored: 10, total: 50, emoji: '🎬' },
  { id: 6, title: 'ابزارهای بهره‌وری هوش مصنوعی', authored: 10, total: 50, emoji: '⚡' },
  { id: 7, title: 'هوش مصنوعی در کسب‌وکار و کار', authored: 10, total: 50, emoji: '💼' },
  { id: 8, title: 'کدنویسی و ساخت اپلیکیشن', authored: 10, total: 50, emoji: '💻' },
  { id: 9, title: 'اتوماسیون و ایجنت‌های هوشمند', authored: 10, total: 50, emoji: '🤖' },
  { id: 10, title: 'پروژه‌های پیشرفته و چالش‌های تخصصی', authored: 10, total: 50, emoji: '🏆' },
];

export default function App() {
  const [tree, setTree] = useState<TreeResponse | null>(null);
  const [selectedPath, setSelectedPath] = useState<string>('android/app/src/main/java/com/aibuddy/app/MainActivity.kt');
  const [fileContent, setFileContent] = useState<string>('');
  const [loadingFile, setLoadingFile] = useState(false);

  const [labPrompt, setLabPrompt] = useState('پرامپت «درباره قهوه بنویس» را حرفه‌ای کن');
  const [labReply, setLabReply] = useState<string | null>(null);
  const [labError, setLabError] = useState<string | null>(null);
  const [labLoading, setLabLoading] = useState(false);

  useEffect(() => {
    fetch('/api/android-tree')
      .then((r) => r.json())
      .then((data: TreeResponse) => setTree(data))
      .catch(() => {});
  }, []);

  useEffect(() => {
    if (!selectedPath) return;
    setLoadingFile(true);
    fetch(`/api/android-file?path=${encodeURIComponent(selectedPath)}`)
      .then((r) => r.json())
      .then((data) => {
        setFileContent(data.content ?? '');
      })
      .catch(() => setFileContent('// Unable to read file'))
      .finally(() => setLoadingFile(false));
  }, [selectedPath]);

  const testBackendEndpoint = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!labPrompt.trim() || labLoading) return;
    setLabLoading(true);
    setLabReply(null);
    setLabError(null);
    try {
      const res = await fetch('/api/ai-lab', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ prompt: labPrompt, mode: 'improve_prompt' }),
      });
      const data = await res.json();
      if (!res.ok) {
        setLabError(data.error || 'خطا در برقراری ارتباط با سرویس.');
      } else {
        setLabReply(data.reply);
      }
    } catch {
      setLabError('خطای شبکه در ارتباط با سرور.');
    } finally {
      setLabLoading(false);
    }
  };

  const zipMb = tree ? (tree.zipSizeBytes / (1024 * 1024)).toFixed(2) : '3.20';

  return (
    <div dir="rtl" className="min-h-screen bg-[#FFF2DB] text-[#1D2E22]">
      {/* Header Banner */}
      <header className="bg-[#263F2C] text-white border-b-4 border-[#27B53D]">
        <div className="max-w-7xl mx-auto px-6 py-7 flex flex-col lg:flex-row items-start lg:items-center justify-between gap-6">
          <div className="flex items-center gap-4">
            <img
              src="/src/assets/images/buddy_wave_1796682359200.jpg"
              alt="Buddy Mascot"
              className="w-20 h-20 rounded-full object-cover border-3 border-[#27B53D] shadow-lg bg-[#FFF2DB]"
            />
            <div>
              <div className="flex items-center gap-2 text-xs font-bold text-[#D8F5A9] uppercase tracking-wider">
                <Smartphone className="w-4 h-4" />
                <span>پروژه بومی اندروید • Kotlin + Jetpack Compose + Material 3</span>
              </div>
              <h1 className="text-2xl sm:text-3xl font-extrabold mt-1">
                ای‌آی بادی (AI Buddy) — بسته کامل سورس اندروید
              </h1>
              <p className="text-sm text-[#FFF2DB]/85 mt-1">
                با دوست هوشمندت، هوش مصنوعی رو یاد بگیر! • ۱۰ جهان، ۱۱۰ درس کامل فارسی، آزمایشگاه AI و مأموریت‌ها
              </p>
            </div>
          </div>

          <a
            href="/api/download-zip"
            download="ai-buddy-android.zip"
            className="inline-flex items-center gap-3 bg-[#27B53D] hover:bg-[#1D8E2E] text-white font-extrabold px-6 py-3.5 rounded-2xl shadow-lg transition shrink-0"
          >
            <Download className="w-5 h-5" />
            <span>دانلود پروژه اندروید (ZIP • {zipMb} مگابایت)</span>
          </a>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-6 py-8 space-y-8">
        {/* Honest Environment & APK/AAB Status */}
        <section className="bg-[#FFF8EC] border border-[#FFB52E] rounded-2xl p-5 flex items-start gap-4 shadow-sm">
          <AlertTriangle className="w-6 h-6 text-[#D98B00] shrink-0 mt-0.5" />
          <div className="space-y-1.5 text-sm">
            <h2 className="font-extrabold text-[#263F2C] text-base">
              وضعیت کامپایل APK / AAB و شبیه‌ساز در این محیط ابری
            </h2>
            <p className="text-[#536959] leading-relaxed">
              کد کامل پروژه بومی اندروید در پوشه <code className="bg-white px-1.5 py-0.5 rounded border">/android</code> ساخته شده و در فایل ZIP قابل دانلود است؛ اما در این کانتینر لینوکس ابری، ابزارهای Android SDK، Java JDK و Android Emulator نصب نیستند. بنابراین تولید مستقیم فایل APK / AAB یا اجرای امولاتور باید پس از دانلود ZIP در Android Studio اجرا شود. همچنین چون راه‌اندازی Firebase توسط شما لغو شد، پروژه به صورت آفلاین-اول با Room و DataStore بدون نیاز به <code className="bg-white px-1.5 py-0.5 rounded border">google-services.json</code> پیکربندی شده است.
            </p>
          </div>
        </section>

        {/* Key Project Metrics */}
        <section className="grid grid-cols-2 lg:grid-cols-4 gap-4">
          <div className="bg-white rounded-2xl p-5 border border-[#E6DEC9] shadow-sm">
            <div className="text-xs font-bold text-[#536959]">فایل‌های داخل پروژه</div>
            <div className="text-2xl font-extrabold text-[#263F2C] mt-1">{tree?.fileCount ?? 56} فایل</div>
            <div className="text-xs text-[#27B53D] font-bold mt-1">Kotlin + Gradle + فونت وزیرمتن</div>
          </div>
          <div className="bg-white rounded-2xl p-5 border border-[#E6DEC9] shadow-sm">
            <div className="text-xs font-bold text-[#536959]">محتوای آموزشی آماده</div>
            <div className="text-2xl font-extrabold text-[#27B53D] mt-1">۱۱۰ درس کامل</div>
            <div className="text-xs text-[#536959] mt-1">در ساختار ۵۰۰ درسی (۱۰ جهان × ۱۰ مرحله)</div>
          </div>
          <div className="bg-white rounded-2xl p-5 border border-[#E6DEC9] shadow-sm">
            <div className="text-xs font-bold text-[#536959]">انواع تمرین تعاملی</div>
            <div className="text-2xl font-extrabold text-[#8156C7] mt-1">۱۰ مدل تمرین</div>
            <div className="text-xs text-[#536959] mt-1">پرامپت‌ساز، تطبیق، ترتیب، مکالمه، آزمون</div>
          </div>
          <div className="bg-white rounded-2xl p-5 border border-[#E6DEC9] shadow-sm">
            <div className="text-xs font-bold text-[#536959]">ذخیره‌سازی و یادآور</div>
            <div className="text-2xl font-extrabold text-[#D98B00] mt-1">Room + DataStore</div>
            <div className="text-xs text-[#536959] mt-1">همراه با WorkManager و تقویم زنجیره</div>
          </div>
        </section>

        {/* Buddy Mascot Pose Gallery */}
        <section className="bg-white rounded-3xl p-6 border border-[#E6DEC9] shadow-sm">
          <div className="flex items-center gap-2 mb-4">
            <Sparkles className="w-5 h-5 text-[#27B53D]" />
            <h2 className="text-lg font-extrabold text-[#263F2C]">
              ۶ حالت سه‌بعدی شخصیت بادی (بسته‌بندی‌شده در res/drawable)
            </h2>
          </div>
          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-4">
            {[
              { img: '/src/assets/images/buddy_wave_1796682359200.jpg', label: 'خوش‌آمد و خانه (buddy_wave)' },
              { img: '/src/assets/images/buddy_celebrate_1796682359626.jpg', label: 'جشن موفقیت (buddy_celebrate)' },
              { img: '/src/assets/images/buddy_think_1796682360185.jpg', label: 'آموزش و تفکر (buddy_think)' },
              { img: '/src/assets/images/buddy_encourage_1796682361013.jpg', label: 'حمایت و تشویق (buddy_encourage)' },
              { img: '/src/assets/images/buddy_sad_1796682373740.jpg', label: 'پاسخ اشتباه (buddy_sad)' },
              { img: '/src/assets/images/buddy_lab_1796682374268.jpg', label: 'آزمایشگاه AI (buddy_lab)' },
            ].map((item) => (
              <div key={item.label} className="bg-[#FFF8EC] rounded-2xl p-3 border border-[#E6DEC9] text-center">
                <img src={item.img} alt={item.label} className="w-full aspect-square object-cover rounded-xl mb-2" />
                <div className="text-xs font-bold text-[#263F2C]">{item.label}</div>
              </div>
            ))}
          </div>
        </section>

        {/* Curriculum Breakdown */}
        <section className="bg-white rounded-3xl p-6 border border-[#E6DEC9] shadow-sm">
          <div className="flex items-center gap-2 mb-4">
            <BookOpen className="w-5 h-5 text-[#27B53D]" />
            <h2 className="text-lg font-extrabold text-[#263F2C]">
              سرفصل ۱۰ جهان آموزشی (۱۱۰ درس تالیف‌شده فارسی + نقشه ۵۰۰ درس)
            </h2>
          </div>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-3">
            {WORLDS.map((w) => (
              <div key={w.id} className="bg-[#FFF8EC] rounded-2xl p-4 border border-[#E6DEC9]">
                <div className="flex items-center justify-between">
                  <span className="text-2xl">{w.emoji}</span>
                  <span className="text-xs font-bold bg-[#D8F5A9] text-[#263F2C] px-2.5 py-1 rounded-lg">
                    {w.authored} درس آماده
                  </span>
                </div>
                <div className="font-bold text-sm text-[#263F2C] mt-2">جهان {w.id}: {w.title}</div>
                <div className="text-xs text-[#536959] mt-1">ظرفیت کامل نقشه: {w.total} درس (۱۰ مرحله)</div>
              </div>
            ))}
          </div>
        </section>

        {/* Android Source Code Browser */}
        <section className="bg-white rounded-3xl p-6 border border-[#E6DEC9] shadow-sm">
          <div className="flex items-center justify-between flex-wrap gap-3 mb-4">
            <div className="flex items-center gap-2">
              <FolderTree className="w-5 h-5 text-[#27B53D]" />
              <h2 className="text-lg font-extrabold text-[#263F2C]">مرورگر سورس‌کد واقعی اندروید</h2>
            </div>
            <span className="text-xs font-bold text-[#536959] dir-ltr font-mono">{selectedPath}</span>
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-12 gap-4">
            <div className="lg:col-span-4 bg-[#FFF8EC] rounded-2xl border border-[#E6DEC9] p-3 max-h-[480px] overflow-y-auto space-y-1">
              {(tree?.files ?? [])
                .filter((f) => f.isText)
                .map((file) => {
                  const active = file.path === selectedPath;
                  return (
                    <button
                      key={file.path}
                      onClick={() => setSelectedPath(file.path)}
                      dir="ltr"
                      className={`w-full text-left px-3 py-2 rounded-xl text-xs font-mono flex items-center gap-2 transition ${
                        active
                          ? 'bg-[#263F2C] text-white font-bold'
                          : 'hover:bg-[#FFF2DB] text-[#1D2E22]'
                      }`}
                    >
                      <FileCode2 className="w-3.5 h-3.5 shrink-0 text-[#27B53D]" />
                      <span className="truncate">{file.path.replace('android/', '')}</span>
                    </button>
                  );
                })}
            </div>

            <div className="lg:col-span-8 bg-[#18221B] text-[#E8F5E9] rounded-2xl p-4 max-h-[480px] overflow-auto">
              <pre dir="ltr" className="text-xs font-mono leading-relaxed whitespace-pre">
                {loadingFile ? '// Loading Kotlin source...' : fileContent}
              </pre>
            </div>
          </div>
        </section>

        {/* Build Instructions & Companion AI Lab Endpoint Tester */}
        <section className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div className="bg-white rounded-3xl p-6 border border-[#E6DEC9] shadow-sm space-y-3">
            <div className="flex items-center gap-2">
              <Terminal className="w-5 h-5 text-[#27B53D]" />
              <h2 className="text-lg font-extrabold text-[#263F2C]">راهنمای ساخت APK و AAB در Android Studio</h2>
            </div>
            <ol className="text-sm text-[#536959] space-y-2 list-decimal list-inside">
              <li>فایل <strong>ai-buddy-android.zip</strong> را از دکمه بالای صفحه دانلود و استخراج کنید.</li>
              <li>پوشه <code className="bg-[#FFF8EC] px-1.5 py-0.5 rounded">android/</code> را در <strong>Android Studio Ladybug+</strong> باز کنید.</li>
              <li>برای ساخت APK آزمایشی یا باندل انتشار AAB در ترمینال اجرا کنید:</li>
            </ol>
            <pre dir="ltr" className="bg-[#18221B] text-[#D8F5A9] p-4 rounded-2xl text-xs font-mono overflow-x-auto">
{`./gradlew testDebugUnitTest
./gradlew assembleDebug       # Outputs APK
./gradlew bundleRelease       # Outputs AAB`}
            </pre>
            <div className="flex items-center gap-2 text-xs text-[#27B53D] font-bold">
              <CheckCircle2 className="w-4 h-4" />
              <span>تمام فونت‌های Vazirmatn و ۶ تصویر بادی در پروژه بسته‌بندی شده‌اند.</span>
            </div>
          </div>

          <div className="bg-white rounded-3xl p-6 border border-[#E6DEC9] shadow-sm space-y-3">
            <div className="flex items-center gap-2">
              <Layers className="w-5 h-5 text-[#8156C7]" />
              <h2 className="text-lg font-extrabold text-[#263F2C]">تست اندپوینت سرور آزمایشگاه AI اندروید (/api/ai-lab)</h2>
            </div>
            <p className="text-xs text-[#536959]">
              اپلیکیشن اندروید کلید API را داخل APK قرار نمی‌دهد و با همین مسیر سرور (در شبیه‌ساز <code dir="ltr">http://10.0.2.2:3000/api/ai-lab</code>) به Gemini متصل می‌شود.
            </p>
            <form onSubmit={testBackendEndpoint} className="flex gap-2">
              <input
                value={labPrompt}
                onChange={(e) => setLabPrompt(e.target.value)}
                className="flex-1 bg-[#FFF8EC] border border-[#E6DEC9] rounded-xl px-3 py-2 text-sm focus:outline-none focus:border-[#8156C7]"
                placeholder="یک پرامپت نمونه برای تست اندپوینت بنویس..."
              />
              <button
                type="submit"
                disabled={labLoading}
                className="bg-[#8156C7] hover:bg-[#6238A6] text-white font-bold px-4 py-2 rounded-xl text-sm flex items-center gap-1.5 disabled:opacity-50"
              >
                <Send className="w-4 h-4" />
                <span>{labLoading ? 'در حال ارسال...' : 'تست'}</span>
              </button>
            </form>
            {labReply && (
              <div className="bg-[#ECFAD4] border border-[#27B53D]/40 rounded-2xl p-3 text-sm whitespace-pre-wrap text-[#1D2E22]">
                {labReply}
              </div>
            )}
            {labError && (
              <div className="bg-[#FFE5E5] border border-[#E53935]/40 rounded-2xl p-3 text-xs text-[#B71C1C]">
                {labError}
              </div>
            )}
          </div>
        </section>
      </main>
    </div>
  );
}
