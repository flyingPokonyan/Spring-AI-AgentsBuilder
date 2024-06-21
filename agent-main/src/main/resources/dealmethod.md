
## 发生丢包率故障的链路，执行停止链路协议
发生丢包率故障的链路，执行停止链路协议

    此问题需要登录网管系统，可按照如下步骤操作：

1. 进入告警管理的告警信息功能页面

2. 点击故障确认下的确认按钮

3. 点击页面下方的确认告警按钮，点击确定按钮

4. 点击故障处理下的处理按钮

5. 点击停止链路协议按钮

6. 进入任务管理-任务列表，成功下发请求

## 对于停止协议的链路，恢复链路协议
对于停止协议的链路，恢复链路协议

    此问题需要登录网管系统，可按照如下步骤操作：

1. 点击故障处理下的恢复按钮，直接下发恢复链路协议

2. 点击处理按钮，进入页面后可点击发起Ping确认按钮 

3. 点击查看确认结果按钮

4. 点击页面下方的链路恢复按钮

5. 成功下发命令

## 解除告警信息
解除告警信息
	
	此问题需要登录网管系统，可按照如下步骤操作：
1. 点击故障确认下的解除按钮

2. 成功解除告警

## Jun 11 17:49:15 219.158.1.47 1080482: RP/0/RP1/CPU0:Jun 11 17:48:09.953 : bgp[1053]: %ROUTING-BGP-5-ADJCHANGE_DETAIL : neighbor 142.250.172.0 Down - BGP Notification received, administrative shutdown (VRF: default; AFI/SAFI: 1/1) (AS: 15169) , 这条告警什么意思？

这条告警意味着BGP邻居 142.250.172.0 的连接已经断开，原因是收到了BGP通知，提示是由于管理原因关闭连接（VRF: default; AFI/SAFI: 1/1）（AS: 15169）。可能是由于网络配置变更或者管理员手动关闭连接导致的。


## ifName=100GE7/2/0/0,Reason=Interface physical link is down，这条告警是什么意思？
这条告警意味着接口名称为100GE7/2/0/0的物理链路已经断开。可能是由于硬件故障、网线问题或者设备之间连接的异常导致的。需要检查物理连接并进行故障排除。

## 219.158.0.193 down，这条告警信息是什么意思？
这条告警信息表明IP地址为219.158.0.193的设备或主机已经下线或不可用。这可能是由于网络故障、设备故障或者连接问题导致的。需要进一步的排查和处理。

## Jun 5 10:56:26 219.158.1.221 171571537: RP/2/RP0/CPU0:Jun 5 10:55:23.165 : invmgr[261]: %PLATFORM-INV-6-NODE_STATE_CHANGE : Node: 2/6/CPU0, state: BRINGDOWN，这条告警信息什么意思？

这条告警信息表明设备板卡节点 2/6/CPU0 的状态发生了变化，变为了 BRINGDOWN。这可能表示该节点被关闭或者处于非活动状态。可能是由于设备关机、维护或者故障导致的状态变化。需要进一步的检查和处理。

## link 广州2_X1-法兰克福2_I1-10G(TG0/0/0/27) miss packets，这条告警什么意思？

这条告警信息表示连接广州2_X1 到法兰克福2_I1 的10G链路（TG0/0/0/27）存在丢包情况。这可能是由于网络拥堵、设备故障或者其他网络问题导致的数据包丢失。需要进一步的排查和处理以解决丢包问题。

## May 30 12:51:23 219.158.1.235 May 30 2024 04:50:19.652 r1-i-jptk-2 %%01BGP/2/hwBgpPeerRouteNumThresholdExceed_active(l):CID=0x80280541-alarmID=0x08790001;The number of routes received from the BGP peer exceeded the alarm threshold. (InstanceId=0, Afi=2, Safi=1, PeerRemoteAddrType=2, PeerRemoteAddr=2620:107:4008:BD24::1, MaxRouteNumber=1000, AlarmThreshold=80)

这条告警信息表示从BGP对等方（Peer）收到的路由数量超过了告警阈值。具体来说，针对实例ID为0、地址族为2、子地址族为1的BGP对等方（Peer）2620:107:4008:BD24::1，接收到的路由数量超过了设定的最大路由数阈值1000，触发了告警阈值80。这可能会导致路由处理性能下降或者其他问题，需要进一步调查和处理。

## May 23 22:30:43 219.158.1.25 CST: 7882007: RP/2/RP0/CPU0:May 23 22:30:43.053 CST: bgp[1061]: %ROUTING-BGP-5-MAXPFX : No. of IPv6 Unicast prefixes received from 2408:8000:9fff::1 has reached 51, max 100，这条告警什么意思？

这条告警信息表示从地址为2408:8000:9fff::1的BGP对等方（Peer）接收到的IPv6单播前缀数量已经达到了51个，而设定的最大允许数量为100个。这表明接收到的IPv6前缀数量接近了设定的最大阈值，可能会对路由表大小和处理性能产生影响。需要注意监控和管理路由前缀数量，以避免潜在的问题。

## Jun 12 10:16:38 219.158.2.62 Jun 12 2024 02:15:32.713 r1-a-fjxm-1 %%01ISIS/2/isisAdjacencyChange_active(l):CID=0x808907db-alarmID=0x0001009e;ISIS adjacency state change. (SysInstance=86, SysLevel=2, CircIndex=52, CircIfIndex=340, LspId=2191.5800.2122.00.00, AdjState=2, IfIndex=340, IfName=100GE2/13/1/1, Reason=Peer router reason, SubReason=During three-way handshake, the received Hello packet did not contain the local system ID)，这条告警是什么意思？

这条告警信息表示ISIS邻居状态发生了变化。具体来说，对于系统实例86、系统级别2、电路索引52、接口索引340、LSP标识为2191.5800.2122.00.00的ISIS邻居，邻居状态由某种原因（Peer router reason）发生了变化，具体是在三方握手期间，接收到的Hello报文中未包含本地系统ID，导致邻居状态变化。这可能需要进一步的调查和处理以恢复邻居关系。
