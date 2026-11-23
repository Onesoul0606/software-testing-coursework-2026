"""Isolated synthetic wrapper checks; never change actual SUT tests or assertions."""
from pathlib import Path
import ctypes,hashlib,json,os,shutil,subprocess,sys,time
RUN=Path(__file__).resolve().parent
ROOT=RUN.parents[2]
sys.stdout.reconfigure(encoding='utf-8')
base=RUN/'synthetic-wrapper-checks';assert not base.exists();base.mkdir()
helper=ROOT/'tests/ci/run_suite.py'
def active(pid):
    from ctypes import wintypes
    kernel=ctypes.WinDLL('kernel32',use_last_error=True)
    kernel.OpenProcess.argtypes=[wintypes.DWORD,wintypes.BOOL,wintypes.DWORD];kernel.OpenProcess.restype=wintypes.HANDLE
    kernel.GetExitCodeProcess.argtypes=[wintypes.HANDLE,ctypes.POINTER(wintypes.DWORD)];kernel.GetExitCodeProcess.restype=wintypes.BOOL
    kernel.CloseHandle.argtypes=[wintypes.HANDLE]
    h=kernel.OpenProcess(0x1000,False,pid)
    if not h:
        assert ctypes.get_last_error()==87,ctypes.get_last_error()
        return False
    try:
        code=wintypes.DWORD();assert kernel.GetExitCodeProcess(h,ctypes.byref(code));return code.value==259
    finally:kernel.CloseHandle(h)
def make_tests(first='pass',decorator='',cleanup=''):
    text='import unittest,os,time,subprocess,sys,json\nfrom pathlib import Path\n'+decorator+'class SyntheticOnly(unittest.TestCase):\n'+cleanup
    for i in range(9):
        body=first if i==0 else 'pass'
        text+=f'    def test_{i:02}(self):\n'+''.join('        '+line+'\n' for line in body.splitlines())
    return text
cases={
 'missing':(None,2,'MISSING_TEST_FILE'),
 'import':('raise RuntimeError("synthetic import failure")\n',2,'IMPORT_ERROR'),
 'zero':('pass\n',2,'ZERO_TESTS'),
 'minimum':('import unittest\nclass TooSmall(unittest.TestCase):\n def test_one(self):pass\n',2,'DISCOVERY_CONTRACT_ERROR'),
 'assertion':(make_tests('self.fail("synthetic assertion")'),1,'TEST_FAILURE'),
 'error':(make_tests('raise RuntimeError("synthetic runner error")'),1,'TEST_FAILURE'),
 'all-skipped':(make_tests(decorator='@unittest.skip("synthetic all-skipped")\n'),1,'TEST_FAILURE'),
 'failure-and-cleanup':(make_tests('self.fail("original synthetic assertion")',cleanup='    @classmethod\n    def setUpClass(cls):\n        cls.addClassCleanup(lambda: (_ for _ in ()).throw(RuntimeError("synthetic cleanup error")))\n'),1,'TEST_FAILURE'),
 'interrupted':(make_tests('raise KeyboardInterrupt'),130,'INTERRUPTED'),
 'collector-error':(make_tests('(Path(os.environ["ST_EVIDENCE_DIR"]).parent/"runner.json").mkdir()'),3,'EVIDENCE_ERROR'),
 'timeout-owned-child':(make_tests('child=subprocess.Popen([sys.executable,"-c","import time; time.sleep(60)"])\nPath(__file__).with_name("synthetic-child.json").write_text(json.dumps({"pid":child.pid}))\ntime.sleep(60)'),124,'TIMEOUT'),
 'success-control':(make_tests(),0,'PASS')}
records=[]
for label,(source,expected,status) in cases.items():
    repo=base/label;testdir=repo/'tests/integration';testdir.mkdir(parents=True);(repo/'tests/ci').mkdir()
    shutil.copyfile(helper,repo/'tests/ci/run_suite.py')
    if source is not None:(testdir/'test_route_reference.py').write_text(source,encoding='utf-8')
    out=repo/'.build/result';cmd=[sys.executable,'-B',str(repo/'tests/ci/run_suite.py'),'--suite','oracle','--output',str(out),'--timeout','1' if label=='timeout-owned-child' else '10']
    p=subprocess.run(cmd,cwd=repo,capture_output=True,timeout=35,env=dict(os.environ,PYTHONDONTWRITEBYTECODE='1'))
    (repo/'parent.stdout').write_bytes(p.stdout);(repo/'parent.stderr').write_bytes(p.stderr)
    result=json.loads((out/'summary.json').read_text());assert p.returncode==expected==result['gate_exit'],(label,p.returncode,result)
    assert result['status']==status,(label,result['status'])
    if label=='all-skipped':assert result['runner']['counts']['skipped']==9 and result['runner']['counts']['executed_non_skipped']==0
    if label=='failure-and-cleanup':assert result['runner']['counts']['unittest_failure_events']==1 and result['runner']['counts']['unittest_error_events']==1
    if label=='timeout-owned-child':
        child=json.loads((testdir/'synthetic-child.json').read_text())['pid'];assert not active(child);result['independent_synthetic_child_dead']=True
    records.append({'case':label,'command':cmd,'expected_exit':expected,'actual_exit':p.returncode,'status':result['status'],'worker_exit':result['worker_exit'],'counts':result['runner'].get('counts') if result['runner'] else None,'child_dead':result.get('independent_synthetic_child_dead')})
# Invalid Java prerequisites: real unchanged assertion methods are imported but never executed.
repo=base/'missing-java';(repo/'tests/ci').mkdir(parents=True);(repo/'tests/integration').mkdir()
shutil.copyfile(helper,repo/'tests/ci/run_suite.py')
for f in ['test_coursework_routes.py','route_reference.py','ilp_fixture.py']:shutil.copyfile(ROOT/'tests/integration'/f,repo/'tests/integration'/f)
env=dict(os.environ,JAVA_HOME=str(repo/'missing-jdk'),PATH='C:/Program Files/Git/cmd',PYTHONDONTWRITEBYTECODE='1')
cmd=[sys.executable,'-B',str(repo/'tests/ci/run_suite.py'),'--suite','coursework-http','--output',str(repo/'.build/result'),'--timeout','10']
p=subprocess.run(cmd,cwd=repo,env=env,capture_output=True,timeout=25);(repo/'parent.stdout').write_bytes(p.stdout);(repo/'parent.stderr').write_bytes(p.stderr)
result=json.loads((repo/'.build/result/summary.json').read_text());assert p.returncode==4 and result['status']=='PREREQUISITE_ERROR'
records.append({'case':'missing-java','actual_exit':p.returncode,'status':result['status'],'worker_exit':result['worker_exit']})
# A second invocation must not alter an existing evidence directory.
repo=base/'success-control';out=repo/'.build/result';before={p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in out.iterdir() if p.is_file()}
p=subprocess.run([sys.executable,'-B',str(repo/'tests/ci/run_suite.py'),'--suite','oracle','--output',str(out)],capture_output=True,timeout=10)
(repo/'duplicate.stderr').write_bytes(p.stderr);assert p.returncode!=0 and before=={p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in out.iterdir() if p.is_file()}
records.append({'case':'duplicate-evidence-directory','actual_exit':p.returncode,'original_evidence_unchanged':True})
http=json.loads((RUN/'coursework-http-windows/http/cleanup.json').read_text());owned=json.loads((RUN/'coursework-http-windows/http/owned-processes.json').read_text());assert all(not active(row['pid']) for row in owned)
result={'status':'PASS','scope':'Isolated synthetic automation checks, not production tests or hosted CI failure verification','checks':records,'actual_http_owned_pids_dead':[x['pid'] for x in owned],'http_cleanup':http,'helper_sha256':hashlib.sha256(helper.read_bytes()).hexdigest()}
(RUN/'failure-propagation.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8');print(json.dumps(result,indent=2))
