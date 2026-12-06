#!/usr/bin/env python3
import pathlib,subprocess,sys
root=pathlib.Path(__file__).resolve().parents[2]
sys.path.insert(0,str(root/'scripts'))
from build_support import java_bin
java=java_bin()
out=root/'output/bridge-protocol-tests';out.mkdir(parents=True,exist_ok=True)
subprocess.run([str(java/'javac'),'-d',str(out),str(root/'runtime-module/src/local/re/screenoff/AppleProtocol.java'),str(root/'runtime-module/src/local/re/screenoff/CallActionGate.java'),str(root/'runtime-module/tests/AppleProtocolTest.java')],check=True)
subprocess.run([str(java/'java'),'-cp',str(out),'local.re.screenoff.AppleProtocolTest'],check=True)

subprocess.run([str(java/'javac'),'-d',str(out),str(root/'runtime-module/src/local/re/screenoff/DashMediaProtocol.java'),str(root/'runtime-module/tests/DashMediaProtocolTest.java')],check=True)
subprocess.run([str(java/'java'),'-cp',str(out),'local.re.screenoff.DashMediaProtocolTest'],check=True)

subprocess.run([str(java/'javac'),'-d',str(out),str(root/'runtime-module/src/local/re/screenoff/ArtworkMatch.java'),str(root/'runtime-module/tests/ArtworkMatchTest.java')],check=True)
subprocess.run([str(java/'java'),'-cp',str(out),'local.re.screenoff.ArtworkMatchTest'],check=True)

subprocess.run([str(java/'javac'),'-d',str(out),str(root/'runtime-module/src/local/re/screenoff/DashVideoProtocol.java'),str(root/'runtime-module/tests/DashVideoProtocolTest.java')],check=True)
subprocess.run([str(java/'java'),'-cp',str(out),'local.re.screenoff.DashVideoProtocolTest'],check=True)

subprocess.run([str(java/'javac'),'-d',str(out),str(root/'runtime-module/src/local/re/screenoff/CallPresentation.java'),str(root/'runtime-module/tests/CallPresentationTest.java')],check=True)
subprocess.run([str(java/'java'),'-cp',str(out),'local.re.screenoff.CallPresentationTest'],check=True)

subprocess.run([str(java/'javac'),'-d',str(out),str(root/'runtime-module/src/local/re/screenoff/AppleProtocol.java'),str(root/'runtime-module/src/local/re/screenoff/NotificationText.java'),str(root/'runtime-module/tests/NotificationTextTest.java')],check=True)
subprocess.run([str(java/'java'),'-cp',str(out),'local.re.screenoff.NotificationTextTest'],check=True)
