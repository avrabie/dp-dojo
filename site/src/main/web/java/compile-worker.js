// Holds javac and TeaVM, both compiled to WebAssembly. Gets Java source files and gives back a WebAssembly program.
let ready = null;

async function unpack(name) {
  const response = await fetch(new URL(name, import.meta.url));
  if (!response.ok) throw new Error("Could not load " + name + " (" + response.status + ")");
  const bytes = new Uint8Array(await response.arrayBuffer());
  const zipped = bytes[0] === 0x1f && bytes[1] === 0x8b;
  if (!zipped) return new Int8Array(bytes.buffer);
  const stream = new Blob([bytes]).stream().pipeThrough(new DecompressionStream("gzip"));
  return new Int8Array(await new Response(stream).arrayBuffer());
}

async function start() {
  const { load } = await import("./teavm-runtime.js");
  const [wasm, javacClasses, teavmClasses] = await Promise.all(
      ["compiler.bin", "classes-for-javac.bin", "classes-for-teavm.bin"].map(unpack));
  const compiler = (await load(wasm)).exports.createCompiler();
  compiler.setSdk(javacClasses);
  compiler.setTeaVMClasslib(teavmClasses);
  return compiler;
}

onmessage = async event => {
  const errors = [];
  try {
    ready ??= start();
    const compiler = await ready;
    postMessage({ status: "compiling" });
    compiler.clearSourceFiles();
    compiler.clearOutputFiles();
    for (const [name, text] of event.data.files) compiler.addSourceFile(name, text);
    const listener = compiler.onDiagnostic(d => {
      if (d.severity === "error") {
        errors.push({ file: String(d.fileName ?? ""), line: d.lineNumber, column: d.type === "javac" ? d.columnNumber : -1, message: String(d.message) });
      }
    });
    let wasm = null;
    try {
      if (compiler.compile() && await compiler.generateWebAssembly({ outputName: "app", mainClass: event.data.main })) {
        wasm = compiler.getWebAssemblyOutputFile("app.wasm").slice();
      }
    } finally {
      listener.destroy();
    }
    postMessage({ status: "done", wasm, errors });
  } catch (e) {
    postMessage({ status: "broken", message: String(e?.message ?? e) });
  }
};
