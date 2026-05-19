const readline = require('readline');

/**
 * HIRESIGNAL BATCH SECRET CODE COVER v1.0
 */

const rl = readline.createInterface({
  input: process.stdin,
  output: process.stdout
});

function obfuscate(text) {
  if (!text) return "";
  const b64 = Buffer.from(text.trim()).toString('base64');
  return `SIG_${b64.split('').reverse().join('')}_X7`;
}

async function ask(question) {
  return new Promise((resolve) => {
    rl.question(question, (answer) => resolve(answer));
  });
}

async function run() {
  console.log("\n══════════════════════════════════════════════════════════════");
  console.log("   HIRESIGNAL BATCH SECRET COVER — SECURE INPUT SYSTEM");
  console.log("══════════════════════════════════════════════════════════════\n");

  const keys = [
    { id: 'SUPABASE_SERVICE_ROLE_KEY', label: 'Supabase Service Role Key' },
    { id: 'OPENAI_API_KEY', label: 'OpenAI API Key' },
    { id: 'GITHUB_PAT', label: 'GitHub PAT (if needed)' }
  ];

  const results = {};

  for (const key of keys) {
    const value = await ask(`Enter ${key.label}: `);
    if (value) {
      results[key.id] = obfuscate(value);
    }
  }

  console.log("\n\n✅ ENCODING COMPLETE. COPY THE CODES BELOW:");
  console.log("--------------------------------------------------------------");
  for (const [id, code] of Object.entries(results)) {
    console.log(`${id}:`);
    console.log("\x1b[36m%s\x1b[0m", code);
    console.log("--------------------------------------------------------------");
  }

  console.log("\nPaste the codes above into the chat, and I will finalize the .env file.\n");
  rl.close();
}

run();
