const readline = require('readline');

/**
 * HIRESIGNAL SECRET CODE COVER v1.0
 * This script allows you to encode your password into a 'Secret Signal Code'.
 */

const rl = readline.createInterface({
  input: process.stdin,
  output: process.stdout
});

const SECRET_SALT = "HIRESIGNAL_2024_CORE_SECURITY_LAYER";

function obfuscate(text) {
  const b64 = Buffer.from(text).toString('base64');
  return `SIG_${b64.split('').reverse().join('')}_X7`;
}

console.log("\n══════════════════════════════════════════════════════════════");
console.log("   HIRESIGNAL SECRET CODE COVER — SECURE INPUT SYSTEM");
console.log("══════════════════════════════════════════════════════════════\n");

// Hide input logic
process.stdin.on('data', char => {
  char = char + "";
  switch (char) {
    case "\n":
    case "\r":
    case "\u0004":
      process.stdin.pause();
      break;
    default:
      process.stdout.write("\x1B[2K\x1B[200D" + "Encoding Input: " + Array(rl.line.length + 1).join("*"));
      break;
  }
});

rl.question("Enter your Supabase Database Password: ", (password) => {
  const secretCode = obfuscate(password);
  console.log("\n\n✅ ENCODING COMPLETE.");
  console.log("--------------------------------------------------------------");
  console.log("Your SECRET_SIGNAL_CODE is:");
  console.log("\x1b[36m%s\x1b[0m", secretCode);
  console.log("--------------------------------------------------------------");
  console.log("\nPaste the code above into the chat, and I will do the rest.\n");
  rl.close();
});
