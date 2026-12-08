export default function handler(req, res) {
    const now = new Date();
    const dayKey = now.toISOString().slice(0, 10);
    let hash = 0;
    for (let i = 0; i < dayKey.length; i++) {
        hash = ((hash << 5) - hash + dayKey.charCodeAt(i)) | 0;
    }
    const dailyStage = 1 + (Math.abs(hash) % 24);

    res.setHeader('Cache-Control', 's-maxage=60, stale-while-revalidate=300');
    res.setHeader('Content-Type', 'application/json');
    res.status(200).json({
        ok: true,
        app: 'MIND BEND ∞',
        version: '3.0',
        dayKey,
        dailyStage,
        serverTime: now.toISOString()
    });
}
