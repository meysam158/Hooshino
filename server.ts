import express from 'express';
import fs from 'fs';
import path from 'path';
import { GoogleGenAI } from '@google/genai';
import { createServer as createViteServer } from 'vite';
import dotenv from 'dotenv';

dotenv.config();

const PORT = 3000;
const ANDROID_ROOT = path.resolve(process.cwd(), 'android');
const ZIP_PATH = path.resolve(process.cwd(), 'public', 'ai-buddy-android.zip');

function getAiClient(): GoogleGenAI | null {
  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey || apiKey === 'MY_GEMINI_API_KEY') {
    return null;
  }
  return new GoogleGenAI({
    apiKey,
    httpOptions: {
      headers: {
        'User-Agent': 'aistudio-build',
      },
    },
  });
}

function listAndroidFiles(dir: string, base: string = ANDROID_ROOT): Array<{ path: string; size: number; isText: boolean }> {
  if (!fs.existsSync(dir)) return [];
  const entries = fs.readdirSync(dir, { withFileTypes: true }).sort((a, b) => a.name.localeCompare(b.name));
  const results: Array<{ path: string; size: number; isText: boolean }> = [];

  for (const entry of entries) {
    const fullPath = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      results.push(...listAndroidFiles(fullPath, base));
    } else {
      const rel = path.relative(base, fullPath).replace(/\\/g, '/');
      const stat = fs.statSync(fullPath);
      const ext = path.extname(entry.name).toLowerCase();
      const isText = ['.kt', '.kts', '.xml', '.toml', '.properties', '.pro', '.md', '.json'].includes(ext);
      results.push({ path: `android/${rel}`, size: stat.size, isText });
    }
  }
  return results;
}

async function startServer() {
  const app = express();
  app.use(express.json({ limit: '256kb' }));

  app.get('/api/android-tree', (_req, res) => {
    const files = listAndroidFiles(ANDROID_ROOT);
    const zipSize = fs.existsSync(ZIP_PATH) ? fs.statSync(ZIP_PATH).size : 0;
    res.json({
      fileCount: files.length,
      zipSizeBytes: zipSize,
      files,
    });
  });

  app.get('/api/android-file', (req, res) => {
    const requested = typeof req.query.path === 'string' ? req.query.path : '';
    const cleaned = requested.replace(/^android\//, '');
    const resolved = path.resolve(ANDROID_ROOT, cleaned);
    if (!resolved.startsWith(ANDROID_ROOT + path.sep) && resolved !== ANDROID_ROOT) {
      res.status(400).json({ error: 'Invalid file path' });
      return;
    }
    if (!fs.existsSync(resolved) || fs.statSync(resolved).isDirectory()) {
      res.status(404).json({ error: 'File not found' });
      return;
    }
    res.json({
      path: requested,
      content: fs.readFileSync(resolved, 'utf8'),
    });
  });

  app.get('/api/download-zip', (_req, res) => {
    if (!fs.existsSync(ZIP_PATH)) {
      res.status(404).json({ error: 'ZIP archive not generated yet.' });
      return;
    }
    res.download(ZIP_PATH, 'ai-buddy-android.zip');
  });

  app.post('/api/ai-lab', async (req, res) => {
    const prompt = typeof req.body?.prompt === 'string' ? req.body.prompt.trim() : '';
    const mode = typeof req.body?.mode === 'string' ? req.body.mode : 'ask_ai';

    if (!prompt || prompt.length > 2000) {
      res.status(400).json({ error: 'لطفاً یک متن معتبر (حداکثر ۲۰۰۰ کاراکتر) ارسال کنید.' });
      return;
    }

    const ai = getAiClient();
    if (!ai) {
      res.status(503).json({
        error: 'کلید سرویس Gemini در سرور پیکربندی نشده است (Settings > Secrets).',
      });
      return;
    }

    const modeInstructions: Record<string, string> = {
      improve_prompt:
        'کاربر یک پرامپت نوشته است. نقاط ضعف آن را در ۲-۳ نکته کوتاه به فارسی بگو و سپس یک نسخه ارتقایافته حرفه‌ای با نقش، زمینه و قالب خروجی بده.',
      ask_ai:
        'به سوال کاربر درباره هوش مصنوعی با لحن صمیمی، دقیق و آموزشی به زبان فارسی روان و همراه با یک مثال ملموس پاسخ بده.',
      explain_concept:
        'مفهوم مورد نظر کاربر را به زبان خیلی ساده فارسی، بدون اصطلاحات پیچیده غیرضروری و همراه با یک تشبیه روزمره توضیح بده.',
      real_task:
        'برای مسئله واقعی کاربر یک برنامه اقدام ۳ تا ۵ مرحله‌ای و یک پرامپت آماده به فارسی ارائه بده.',
    };

    try {
      const response = await ai.models.generateContent({
        model: 'gemini-4-hydrogen',
        contents: prompt,
        config: {
          systemInstruction:
            'تو «بادی» دستیار هوشمند و مهربان اپلیکیشن آموزشی ای‌آی بادی هستی. همیشه به فارسی سلیس و شفاف پاسخ بده. از زیاده‌گویی پرهیز کن. ' +
            (modeInstructions[mode] ?? modeInstructions.ask_ai),
        },
      });
      res.json({
        reply: response.text ?? 'پاسخی دریافت نشد.',
        model: 'gemini-4-hydrogen',
      });
    } catch (err) {
      console.error('Gemini API error:', err);
      res.status(502).json({
        error: 'ارتباط با سرویس Gemini موقتاً با خطا مواجه شد.',
      });
    }
  });

  if (process.env.NODE_ENV !== 'production') {
    const vite = await createViteServer({
      server: { middlewareMode: true },
      appType: 'spa',
    });
    app.use(vite.middlewares);
  } else {
    const distPath = path.resolve(process.cwd(), 'dist');
    app.use(express.static(distPath));
    app.get('*', (_req, res) => {
      res.sendFile(path.join(distPath, 'index.html'));
    });
  }

  app.listen(PORT, '0.0.0.0', () => {
    console.log(`AI Buddy Companion & Android Project Hub running on http://0.0.0.0:${PORT}`);
  });
}

startServer();
