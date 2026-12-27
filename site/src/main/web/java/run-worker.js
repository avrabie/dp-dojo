// Runs one compiled program. It gets a worker of its own, so the page can stop a program that never ends.
const LIMIT = 50000;

onmessage = async event => {
  let line = "";
  let size = 0;
  const put = c => {
    line += String.fromCharCode(c);
    if (++size > LIMIT) {
      postMessage({ status: "ended", how: "output" });
      close();
      throw new Error("Too much output");
    }
    if (c === 10) {
      postMessage({ status: "output", text: line });
      line = "";
    }
  };
  let how = "finished";
  try {
    const { load } = await import("./teavm-runtime.js");
    const program = await load(event.data, {
      installImports(o) {
        o.teavmConsole.putcharStdout = put;
        o.teavmConsole.putcharStderr = () => {};
      }
    });
    postMessage({ status: "started" });
    program.exports.main([]);
  } catch (e) {
    how = e instanceof RangeError || /call stack|recursion/i.test(String(e?.message)) ? "deep" : "crashed";
  }
  if (line) postMessage({ status: "output", text: line });
  postMessage({ status: "ended", how });
};
