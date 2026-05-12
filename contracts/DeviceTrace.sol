// SPDX-License-Identifier: MIT
pragma solidity ^0.6.10;

contract DeviceTrace {
    struct FlowRecord {
        string eventType;
        string dataHash;
        string operator;
        uint256 timestamp;
    }

    mapping(string => FlowRecord[]) private deviceFlows;

    event DeviceRegistered(string deviceCode, string eventType, string dataHash, string operator, uint256 timestamp);
    event FlowRecordAdded(string deviceCode, string eventType, string dataHash, string operator, uint256 timestamp);

    function registerDevice(
        string memory deviceCode,
        string memory eventType,
        string memory dataHash,
        string memory operator,
        uint256 timestamp
    ) public {
        deviceFlows[deviceCode].push(FlowRecord(eventType, dataHash, operator, timestamp));
        emit DeviceRegistered(deviceCode, eventType, dataHash, operator, timestamp);
    }

    function addFlowRecord(
        string memory deviceCode,
        string memory eventType,
        string memory dataHash,
        string memory operator,
        uint256 timestamp
    ) public {
        require(deviceFlows[deviceCode].length > 0, "device not registered");
        deviceFlows[deviceCode].push(FlowRecord(eventType, dataHash, operator, timestamp));
        emit FlowRecordAdded(deviceCode, eventType, dataHash, operator, timestamp);
    }

    function getDeviceFlowCount(string memory deviceCode) public view returns (uint256) {
        return deviceFlows[deviceCode].length;
    }

    function getDeviceFlowByIndex(string memory deviceCode, uint256 index)
        public
        view
        returns (string memory eventType, string memory dataHash, string memory operator, uint256 timestamp)
    {
        require(index < deviceFlows[deviceCode].length, "flow index out of range");
        FlowRecord storage flow = deviceFlows[deviceCode][index];
        return (flow.eventType, flow.dataHash, flow.operator, flow.timestamp);
    }

    function getLatestDeviceStatus(string memory deviceCode)
        public
        view
        returns (string memory eventType, string memory dataHash, string memory operator, uint256 timestamp)
    {
        require(deviceFlows[deviceCode].length > 0, "device not registered");
        FlowRecord storage flow = deviceFlows[deviceCode][deviceFlows[deviceCode].length - 1];
        return (flow.eventType, flow.dataHash, flow.operator, flow.timestamp);
    }
}
