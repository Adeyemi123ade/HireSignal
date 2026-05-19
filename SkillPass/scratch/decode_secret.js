const code = "SIG_RFHNWBnMPl0TRhXeLlGR3RDSrt2TCZFO38UZXN1MlN2TxRDbGl0MMN0b15SUmp3a61keFRkTwsGRNl3bql0dohlWpdXeNVTT65kenR0TzMGVNZTSDRGas1WSzl0UaNXOtNmZWJTWwplbjxmTulkNJNlWzlTbjl2dpl0d41WZqh2RhVDdXRmNw1WZ4h3VhtWOHpFMk1WS2kUaaxmSul0cJNlW6ZUbZhmQYRmeKl2Tp10MjBnS5VmL5o0QWhFcrlkNJN0Y1IlbJNXSp5UMJpXVJpUaPl2YHJGaKlXZ_X7";

function deobfuscate(code) {
  let inner = code.startsWith("SIG_") ? code.substring(4) : code;
  if (inner.endsWith("_X7")) inner = inner.substring(0, inner.length - 3);
  
  const b64 = inner.split('').reverse().join('');
  return Buffer.from(b64, 'base64').toString();
}

try {
    console.log("SUPABASE_KEY: " + deobfuscate(code));
} catch (e) {
    console.log("FAILED: " + e.message);
}
