// Compiles and runs Java in the browser. The Java side of the page calls window.runJava, see code/JavaRunner.java.
(() => {
  const base = new URL("java/", document.currentScript.src);
  let compiler = null;
  let busy = false;

  function compile(files, main, onStatus) {
    return new Promise((resolve, reject) => {
      const first = compiler === null;
      if (first) onStatus("loading");
      compiler ??= new Worker(new URL("compile-worker.js", base), { type: "module" });
      const fail = message => {
        // A failed compiler can't be used again. The next run starts a new one.
        compiler?.terminate();
        compiler = null;
        reject(new Error(message));
      };
      compiler.onerror = e => fail(e.message || "The Java compiler didn't start.");
      compiler.onmessage = ({ data }) => {
        if (data.status === "compiling") onStatus("compiling");
        else if (data.status === "done") resolve(data);
        else fail(data.message);
      };
      compiler.postMessage({ files, main });
    });
  }

  function run(wasm, timeLimit) {
    return new Promise((resolve, reject) => {
      const worker = new Worker(new URL("run-worker.js", base), { type: "module" });
      let output = "";
      let timer = 0;
      const end = how => {
        clearTimeout(timer);
        worker.terminate();
        resolve({ how, output });
      };
      worker.onerror = e => { clearTimeout(timer); worker.terminate(); reject(new Error(e.message || "The program didn't start.")); };
      worker.onmessage = ({ data }) => {
        if (data.status === "started") timer = setTimeout(() => end("slow"), timeLimit);
        else if (data.status === "output") output += data.text;
        else end(data.how);
      };
      worker.postMessage(wasm);
    });
  }

  window.runJava = async (name1, text1, name2, text2, main, timeLimit, onStatus, onErrors, onOutput, onFailure) => {
    if (busy) return;
    busy = true;
    try {
      const built = await compile([[name1, text1], [name2, text2]], main, onStatus);
      if (!built.wasm) {
        const e = built.errors[0] ?? { file: "", line: -1, column: -1, message: "The compiler stopped without a message." };
        onErrors(e.file, e.line, e.column, e.message);
        return;
      }
      onStatus("running");
      const result = await run(built.wasm, timeLimit);
      onOutput(result.how, result.output);
    } catch (e) {
      onFailure(String(e?.message ?? e));
    } finally {
      busy = false;
    }
  };
})();
