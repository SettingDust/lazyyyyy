"""Run both bootstrap checks with python tests/verify_bootstrap.py and JDK 17+."""
from pathlib import Path
from subprocess import run
from tempfile import TemporaryDirectory

tests = Path(__file__).resolve().parent
src = tests.parent / 'src'
production = [
    src / 'common/common/main/java/settingdust/lazyyyyy/bootstrap/util/ServiceLoaderUtil.java',
    src / 'faster-mixin/main/java/settingdust/lazyyyyy/bootstrap/faster_mixin/resource_provider/IResourceProvider.java',
]
checks = [tests / 'service-loader/ServiceLoaderTest.java', tests / 'faster-mixin/ResourceProviderTest.java']

# Only the external API surface used by these two helpers is needed for the standalone checks.
with TemporaryDirectory() as tmp:
    out = Path(tmp)
    sources = {
        'org.jetbrains.annotations.Nullable': 'public @interface Nullable {}',
        'org.spongepowered.asm.logging.ILogger': '''public class ILogger {
            public void warn(String msg, Object... args) {}
            public void debug(String msg, Object... args) {}
        }''',
        'org.spongepowered.asm.mixin.extensibility.IMixinConfigSource': 'public interface IMixinConfigSource {}',
        'org.spongepowered.asm.service.IMixinService': '''public interface IMixinService {
            java.io.InputStream getResourceAsStream(String name);
        }''',
        'org.spongepowered.asm.service.MixinService': '''import org.spongepowered.asm.logging.ILogger;
            public class MixinService {
                public static MixinService getService() { return new MixinService(); }
                public ILogger getLogger(String name) { return new ILogger(); }
            }''',
        'org.apache.logging.log4j.Logger': '''public class Logger {
            public String getName() { return "test"; }
            public void debug(String msg, Object... args) {}
        }''',
        'settingdust.lazyyyyy.bootstrap.Lazyyyyy': '''import org.apache.logging.log4j.Logger;
            public class Lazyyyyy { public static final Logger LOGGER = new Logger(); }''',
    }
    for name, body in sources.items():
        package, _, cls = name.rpartition('.')
        (out / (cls + '.java')).write_text(f'package {package};\n{body}')
    run(['javac', '-d', tmp, *production, *out.glob('*.java'), *checks], check=True)
    (out / 'META-INF/services').mkdir(parents=True)
    for check in checks:
        run(['java', '-ea', '-cp', tmp, check.stem], cwd=tmp, check=True, timeout=15)
        print('PASS', check.stem)
