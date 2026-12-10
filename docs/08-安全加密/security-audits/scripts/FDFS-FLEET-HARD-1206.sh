#!/bin/sh
# FDFS-FLEET-HARD-1206.sh — FastDFS 存储节点 IR 加固一键脚本(2026-12-06 入侵处置)
# 用途: 归档取证 -> 杀活体beacon(04c613/ypsw/i1snl/d5267族, 含已删除文件形态) -> 断C2 -> 清/dev/shm与/tmp -> noexec加固 -> fdfs配置收紧
# 用法(在能 SSH 到各存储机的入口机上, 如 5.40):
#   for t in 192.168.5.104 192.168.5.105 192.168.5.108 192.168.5.109 192.168.5.110 192.168.5.111 192.168.5.112 192.168.5.113 192.168.5.114 192.168.5.115 192.168.5.117 192.168.5.118 192.168.5.119 192.168.5.120; do
#     scp FDFS-FLEET-HARD-1206.sh root@$t:/root/ && ssh root@$t 'sh /root/FDFS-FLEET-HARD-1206.sh'
#   done
# 幂等可重复执行; 5.102/5.116 已由 IR 完成, 重跑无害。
echo "==== HOST $(hostname) ===="
mkdir -p /root/ir-evidence-1206
echo "==1.取证归档=="
tar czf /root/ir-evidence-1206/shm-tmp-snap.tar.gz /dev/shm /tmp 2>/dev/null
ls -la /root/ir-evidence-1206/shm-tmp-snap.tar.gz | awk '{print "  snap:",$5"B"}'
echo "==2.活体beacon(含已删除文件形态)=="
KILLED=0
for p in /proc/[0-9]*; do
  exe=$(readlink "$p/exe" 2>/dev/null)
  case "$exe" in
    *deleted*|*04c613*|*ypsw*|*i1snl*|*d5267*|*/dev/shm/*|*/tmp/.?*)
      echo "  HIT ${p##*/} -> $exe"
      kill -9 "${p##*/}" 2>/dev/null && KILLED=$((KILLED+1)) ;;
  esac
done
echo "  killed: $KILLED"
echo "==3.断C2=="
for ip in 104.21.9.236 172.67.131.17; do
  iptables -C OUTPUT -d "$ip" -j DROP 2>/dev/null || { iptables -I OUTPUT -d "$ip" -j DROP && echo "  dropped $ip"; }
done
echo "==4.清/dev/shm与/tmp=="
tar czf /root/ir-evidence-1206/shm-tmp-preclean.tar.gz /dev/shm /tmp 2>/dev/null
rm -f /dev/shm/* 2>/dev/null
for f in /dev/shm/.[a-zA-Z]*; do [ -e "$f" ] && rm -f "$f"; done
find /tmp -mindepth 1 -maxdepth 1 ! -name "hsperfdata_root" ! -name ".ICE-unix" ! -name ".X11-unix" ! -name "systemd-private-*" -exec rm -rf {} + 2>/dev/null
echo "  shm:$(ls -a /dev/shm | wc -l) tmp:$(ls /tmp | wc -l)"
echo "==5.noexec加固(/dev/shm+/tmp)=="
mount -o remount,noexec,nosuid,nodev /dev/shm 2>/dev/null && echo "  shm-remounted"
if grep -q "/dev/shm" /etc/fstab; then
  sed -i -E "s|(/dev/shm[[:space:]]*tmpfs[[:space:]]*)defaults|\1noexec,nosuid,nodev|; s|(tmpfs[[:space:]]*/dev/shm[[:space:]]*tmpfs[[:space:]]*)rw|\1rw,noexec,nosuid,nodev|" /etc/fstab
else
  echo "tmpfs /dev/shm tmpfs noexec,nosuid,nodev 0 0" >> /etc/fstab
fi
MT=$(df -P /tmp | tail -1 | awk '{print $6}')
if [ "$MT" = "/" ]; then
  mount --bind /tmp /tmp 2>/dev/null && mount -o remount,bind,noexec,nosuid,nodev /tmp 2>/dev/null && echo "  tmp-bind"
  grep -qE "^/tmp /tmp " /etc/fstab || echo "/tmp /tmp none bind,noexec,nosuid,nodev 0 0" >> /etc/fstab
else
  mount -o remount,noexec,nosuid,nodev "$MT" 2>/dev/null && echo "  tmp-remounted($MT)"
fi
printf '#!/bin/sh\necho X\n' > /dev/shm/t.sh; chmod +x /dev/shm/t.sh
O1=$(/dev/shm/t.sh 2>&1 | head -1); echo "  exec-test-shm: ${O1:-DENIED-OK}"; rm -f /dev/shm/t.sh
printf '#!/bin/sh\necho X\n' > /tmp/t2.sh; chmod +x /tmp/t2.sh
O2=$(/tmp/t2.sh 2>&1 | head -1); echo "  exec-test-tmp: ${O2:-DENIED-OK}"; rm -f /tmp/t2.sh
echo "==6.fdfs配置收紧=="
chmod 600 /etc/fdfs/*.conf 2>/dev/null && echo "  conf-600"
echo "==7.持久化排查=="
grep -rn "04c613\|/dev/shm\|ypsw\|i1snl\|d5267" /etc/rc.local /etc/rc.d/rc.local /var/spool/cron/ /etc/cron.d /etc/systemd/system /etc/init.d /root/.bashrc /etc/profile /etc/ld.so.preload 2>/dev/null | head -6 || true
ls /etc/ld.so.preload 2>/dev/null || echo "  no-ld.so.preload"
echo "==8.authkeys留痕(只看不改)=="
wc -l < /root/.ssh/authorized_keys 2>/dev/null
awk '{print "  key"NR": len="length($0)}' /root/.ssh/authorized_keys 2>/dev/null | head -5
echo "==9.复查=="
echo "  c2-conn: $((ss -tnp 2>/dev/null || netstat -antp) | grep -c '104.21\|172.67' )"
echo "  shm-exec-test见上; 重启本机后 fstab 生效"
echo "==== $(hostname) DONE ===="
