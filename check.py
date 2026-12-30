from pathlib import Path
import json,os,subprocess,shutil,hashlib,sys,zipfile,tempfile
root=Path(__file__).resolve().parent
build=root/'build'
if '--accept-eula' not in sys.argv:
    sys.exit('Read https://aka.ms/MinecraftEULA and pass --accept-eula only if you agree.')
jar,=list((build/'libs').glob('Female-Gender-Mod*backport.3.jar'))
with zipfile.ZipFile(jar) as z:
    assert not any('/checks/' in s for s in z.namelist())
    assert 'LICENSE' in z.namelist()
    for name in z.namelist():
        if name.endswith(('.class','.json','.toml')):
            data=z.read(name).lower()
            for marker in (b'wfgm.celestialfault.dev',b'cloudsync',b'cloud_sync',b'cloud_server',b'syncverbosity',b'cloud_settings',b'java/net/http/httpclient'):
                assert marker not in data, (name,marker)
    assert any(n.endswith('/NeoSync.class') for n in z.namelist())
digest=hashlib.sha256(jar.read_bytes()).hexdigest()
test=Path(tempfile.mkdtemp(prefix='installed-',dir=build))
print(test,digest,flush=True)
for side in ['server','client']:
    rt=json.loads((build/(side+'.json')).read_text())
    game=test/side
    mods=game/'mods'
    mods.mkdir(parents=True)
    shutil.copy(jar,mods)
    shutil.copy(build/'checks/fgm-checks.jar',mods)
    assert hashlib.sha256((mods/jar.name).read_bytes()).hexdigest()==digest
    (game/'config').mkdir()
    (game/'config/fml.toml').write_text('earlyWindowControl = false\n')
    if side=='server':
        (game/'eula.txt').write_text('eula=true\n')
        (game/'server.properties').write_text('server-ip=127.0.0.1\nserver-port=0\nview-distance=3\nsimulation-distance=3\ngenerate-structures=false\nlevel-type=flat\ngenerator-settings={"layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:dirt","height":2},{"block":"minecraft:grass_block","height":1}],"biome":"minecraft:plains"}\n')
    else:
        world=game/'saves/FGM-Test'
        world.mkdir(parents=True)
        shutil.copy(test/'server/world/level.dat',world)
        (game/'options.txt').write_text('lang:en_us\nrenderDistance:5\nsimulationDistance:5\nonboardAccessibility:false\npauseOnLostFocus:false\ntutorialStep:none\nguiScale:2\n')
    args=game/'launch.args'
    def read(kind):return (build/'moddev'/(side+'Run'+kind+'Args.txt')).read_text()
    assert all('build/classes' not in Path(x).as_posix() and 'build/resources' not in Path(x).as_posix() for x in rt['cp'])
    args.write_text(read('Vm')+'\n-Xmx3G\n-cp\n"'+os.pathsep.join(Path(x).as_posix() for x in rt['cp'])+'"\n'+read('Program')+'\n')
    env={k:v for k,v in os.environ.items() if k.upper() not in ['MOD_CLASSES','FML_MOD_CLASSES','CLASSPATH']}
    log=game/'check.log'
    with log.open('wb') as f:
        subprocess.run([rt['java'],'@'+str(args)],cwd=game,stdout=f,stderr=subprocess.STDOUT,env=env,timeout=170,check=True,creationflags=getattr(subprocess,'CREATE_NO_WINDOW',0))
    s=log.read_text(errors='replace')
    assert ('FGM_SERVER_STARTED' if side=='server' else 'FGM_CLIENT_PASS') in s
    if side=='client':
        assert s.count('FGM_GRID_PASS') == 2 and 'FGM_CONFIG_PASS' in s and all((game/'screenshots'/('fgm-'+n+'.png')).stat().st_size>1000 for n in ['player','settings','wardrobe','uv','uv-large'])
    print(side,'passed',flush=True)
