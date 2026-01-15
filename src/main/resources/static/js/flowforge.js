// WorkflowAutomationSystem - Unified Single Page Application

let nodes = [];
let selectedNode = null;
let currentWorkflowType = 'ingestion';
let workflowId = null;

// Initialize on page load
document.addEventListener('DOMContentLoaded', function () {
  initializeApp();
});

function initializeApp() {
  setupDragAndDrop();
  setupTabs();
  setupWorkflowTabs();
  createDefaultWorkflow();
}

// Setup drag and drop
function setupDragAndDrop() {
  const nodeItems = document.querySelectorAll('.node-item');
  const canvas = document.getElementById('canvasContent');

  nodeItems.forEach(item => {
    item.addEventListener('dragstart', handleDragStart);
  });

  canvas.addEventListener('dragover', handleDragOver);
  canvas.addEventListener('drop', handleDrop);
}

function handleDragStart(e) {
  e.dataTransfer.effectAllowed = 'copy';
  e.dataTransfer.setData('nodeType', e.currentTarget.dataset.nodeType);
}

function handleDragOver(e) {
  e.preventDefault();
  e.dataTransfer.dropEffect = 'copy';
}

function handleDrop(e) {
  e.preventDefault();
  const nodeType = e.dataTransfer.getData('nodeType');
  const rect = e.currentTarget.getBoundingClientRect();
  const x = e.clientX - rect.left + e.currentTarget.scrollLeft;
  const y = e.clientY - rect.top + e.currentTarget.scrollTop;

  addNodeToCanvas(nodeType, x, y);
}

// Add node to canvas
function addNodeToCanvas(nodeType, x, y) {
  const node = {
    id: Date.now(),
    nodeType: nodeType,
    position: nodes.length,
    nodeLabel: getNodeLabel(nodeType),
    configuration: '',
    x: x,
    y: y
  };

  nodes.push(node);
  renderNode(node);
  drawConnections();
  hideEmptyState();
}

function getNodeLabel(nodeType) {
  const labels = {
    'INPUT': 'Input',
    'STORE': 'Store',
    'RAG': 'RAG',
    'MEMORY': 'Memory',
    'OUTPUT': 'Output'
  };
  return labels[nodeType] || nodeType;
}

function getNodeIcon(nodeType) {
  const icons = {
    'INPUT': 'fa-arrow-right',
    'STORE': 'fa-database',
    'RAG': 'fa-search',
    'MEMORY': 'fa-brain',
    'OUTPUT': 'fa-arrow-left'
  };
  return icons[nodeType] || 'fa-circle';
}

function getNodeDescription(nodeType) {
  const descriptions = {
    'INPUT': 'Provide text or a file',
    'STORE': 'Save content to a KB',
    'RAG': 'Query a KB for answers',
    'MEMORY': 'Remembers conversation',
    'OUTPUT': 'Displays final result'
  };
  return descriptions[nodeType] || '';
}

// Render node on canvas
function renderNode(node) {
  const container = document.getElementById('canvasContent');
  const nodeElement = document.createElement('div');
  nodeElement.className = 'workflow-node';
  nodeElement.style.left = node.x + 'px';
  nodeElement.style.top = node.y + 'px';
  nodeElement.dataset.nodeId = node.id;

  nodeElement.innerHTML = `
        <div class="node-header">
            <i class="fas ${getNodeIcon(node.nodeType)} node-icon"></i>
            <div class="node-title">${node.nodeLabel}</div>
        </div>
        <div class="node-description">${getNodeDescription(node.nodeType)}</div>
        <div class="node-actions">
            <button class="btn-node-delete" onclick="deleteNode(${node.id})">
                <i class="fas fa-times"></i> Delete
            </button>
        </div>
        <div class="connection-point input"></div>
        <div class="connection-point output"></div>
    `;

  // Make node draggable
  nodeElement.draggable = true;
  nodeElement.addEventListener('dragstart', (e) => {
    e.dataTransfer.effectAllowed = 'move';
    e.dataTransfer.setData('nodeId', node.id);
  });

  // Click to select
  nodeElement.addEventListener('click', (e) => {
    if (!e.target.closest('.btn-node-delete')) {
      selectNode(node);
    }
  });

  container.appendChild(nodeElement);
}

// Select node
function selectNode(node) {
  // Remove previous selection
  document.querySelectorAll('.workflow-node').forEach(el => {
    el.classList.remove('selected');
  });

  // Add selection to current node
  const nodeElement = document.querySelector(`[data-node-id="${node.id}"]`);
  if (nodeElement) {
    nodeElement.classList.add('selected');
  }

  selectedNode = node;
  showNodeConfiguration(node);
}

// Show node configuration
function showNodeConfiguration(node) {
  const configContent = document.getElementById('nodeConfigContent');
  configContent.innerHTML = `
        <div class="config-form">
            <div class="form-group">
                <label>Node Type</label>
                <input type="text" value="${node.nodeType}" readonly>
            </div>
            <div class="form-group">
                <label>Node Label</label>
                <input type="text" id="configNodeLabel" value="${node.nodeLabel}">
            </div>
            <div class="form-group">
                <label>Configuration (JSON)</label>
                <textarea id="configNodeConfig" rows="4">${node.configuration || ''}</textarea>
            </div>
            <button class="btn-update" onclick="updateNodeConfig()">
                <i class="fas fa-save"></i> Update
            </button>
        </div>
    `;
}

// Update node configuration
function updateNodeConfig() {
  if (!selectedNode) return;

  selectedNode.nodeLabel = document.getElementById('configNodeLabel').value;
  selectedNode.configuration = document.getElementById('configNodeConfig').value;

  // Update node display
  const nodeElement = document.querySelector(`[data-node-id="${selectedNode.id}"]`);
  if (nodeElement) {
    nodeElement.querySelector('.node-title').textContent = selectedNode.nodeLabel;
  }

  showMessage('Configuration updated successfully!', 'success');
}

// Delete node
function deleteNode(nodeId) {
  if (!confirm('Delete this node?')) return;

  nodes = nodes.filter(n => n.id !== nodeId);

  // Remove from DOM
  const nodeElement = document.querySelector(`[data-node-id="${nodeId}"]`);
  if (nodeElement) {
    nodeElement.remove();
  }

  drawConnections();

  // Show empty state if no nodes
  if (nodes.length === 0) {
    showEmptyState();
    document.getElementById('nodeConfigContent').innerHTML = '<div class="empty-message">Select a node on the canvas to see its configuration options here.</div>';
  }
}

// Draw connections between nodes
function drawConnections() {
  const svg = document.getElementById('connectionsSvg');
  svg.innerHTML = '';

  // Sort nodes by position
  const sortedNodes = [...nodes].sort((a, b) => a.position - b.position);

  // Draw lines between consecutive nodes
  for (let i = 0; i < sortedNodes.length - 1; i++) {
    const fromNode = sortedNodes[i];
    const toNode = sortedNodes[i + 1];

    const fromElement = document.querySelector(`[data-node-id="${fromNode.id}"]`);
    const toElement = document.querySelector(`[data-node-id="${toNode.id}"]`);

    if (fromElement && toElement) {
      const canvas = document.getElementById('canvasContent');
      const canvasRect = canvas.getBoundingClientRect();

      const fromRect = fromElement.getBoundingClientRect();
      const toRect = toElement.getBoundingClientRect();

      const x1 = fromRect.right - canvasRect.left + canvas.scrollLeft;
      const y1 = fromRect.top + fromRect.height / 2 - canvasRect.top + canvas.scrollTop;
      const x2 = toRect.left - canvasRect.left + canvas.scrollLeft;
      const y2 = toRect.top + toRect.height / 2 - canvasRect.top + canvas.scrollTop;

      const path = document.createElementNS('http://www.w3.org/2000/svg', 'path');
      const d = `M ${x1} ${y1} C ${x1 + 50} ${y1}, ${x2 - 50} ${y2}, ${x2} ${y2}`;
      path.setAttribute('d', d);
      path.setAttribute('class', 'connection-line');
      svg.appendChild(path);
    }
  }
}

// Setup tabs
function setupTabs() {
  const tabs = document.querySelectorAll('.sidebar-tab');
  tabs.forEach(tab => {
    tab.addEventListener('click', function () {
      const tabName = this.dataset.tab;

      // Update tabs
      tabs.forEach(t => t.classList.remove('active'));
      this.classList.add('active');

      // Update panels
      document.querySelectorAll('.tab-panel').forEach(panel => {
        panel.classList.remove('active');
      });
      document.getElementById(tabName + 'Panel').classList.add('active');
    });
  });
}

// Setup workflow type tabs
function setupWorkflowTabs() {
  const tabs = document.querySelectorAll('.workflow-tab');
  tabs.forEach(tab => {
    tab.addEventListener('click', function () {
      const type = this.dataset.type;
      currentWorkflowType = type;

      // Update tabs
      tabs.forEach(t => t.classList.remove('active'));
      this.classList.add('active');
    });
  });
}

// Save workflow
function saveWorkflow() {
  if (nodes.length === 0) {
    showMessage('Please add at least one node to the workflow', 'error');
    return;
  }

  const workflowData = {
    name: currentWorkflowType === 'ingestion' ? 'Ingestion Workflow' : 'Query Workflow',
    description: 'Created from WorkflowAutomationSystem',
    workflowType: currentWorkflowType
  };

  // Create or update workflow
  fetch('/workflows', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(workflowData)
  })
    .then(response => response.json())
    .then(workflow => {
      workflowId = workflow.id;

      // Save nodes
      const nodesToSave = nodes.map((node, index) => ({
        nodeType: node.nodeType,
        position: index,
        nodeLabel: node.nodeLabel,
        configuration: node.configuration
      }));

      return Promise.all(nodesToSave.map(node => {
        return fetch(`/workflows/${workflowId}/nodes`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(node)
        });
      }));
    })
    .then(() => {
      showMessage('Workflow saved successfully!', 'success');
    })
    .catch(error => {
      showMessage('Error saving workflow: ' + error, 'error');
    });
}

// Run workflow
function runWorkflow() {
  const inputData = document.getElementById('executionInput').value;

  if (!inputData.trim()) {
    showMessage('Please enter some input data', 'error');
    return;
  }

  if (nodes.length === 0) {
    showMessage('Please add nodes to the workflow first', 'error');
    return;
  }

  // Show loading
  document.getElementById('executionResults').innerHTML = '<div class="empty-message"><i class="fas fa-spinner fa-spin"></i> Running workflow...</div>';
  document.getElementById('executionStatus').innerHTML = '';

  // Create workflow if not exists
  if (!workflowId) {
    saveWorkflow();
    setTimeout(() => executeWorkflow(inputData), 1000);
  } else {
    executeWorkflow(inputData);
  }
}

function executeWorkflow(inputData) {
  fetch('/executions/run', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      workflowId: workflowId || 1,
      inputData: inputData,
      sessionId: null
    })
  })
    .then(response => response.json())
    .then(data => {
      displayExecutionResult(data);
    })
    .catch(error => {
      document.getElementById('executionResults').innerHTML = `<div class="empty-message" style="color: #ef4444;">Error: ${error}</div>`;
    });
}

// Display execution result
function displayExecutionResult(execution) {
  const resultsDiv = document.getElementById('executionResults');
  const statusDiv = document.getElementById('executionStatus');

  // Show results
  resultsDiv.innerHTML = `
        <div style="margin-bottom: 12px;">
            <strong>Status:</strong> 
            <span style="color: ${execution.status === 'COMPLETED' ? '#10b981' : '#ef4444'}">
                ${execution.status}
            </span>
        </div>
        <div>
            <strong>Output:</strong>
            <div style="margin-top: 8px; white-space: pre-wrap;">${execution.outputData || 'No output'}</div>
        </div>
    `;

  // Show execution status for each node
  statusDiv.innerHTML = '';
  nodes.forEach((node, index) => {
    const li = document.createElement('li');
    li.textContent = `${index + 1}. ${node.nodeLabel}`;
    li.className = execution.status === 'COMPLETED' ? 'completed' : 'running';
    statusDiv.appendChild(li);
  });
}

// Helper functions
function hideEmptyState() {
  const emptyState = document.getElementById('emptyState');
  if (emptyState) {
    emptyState.style.display = 'none';
  }
}

function showEmptyState() {
  const emptyState = document.getElementById('emptyState');
  if (emptyState) {
    emptyState.style.display = 'block';
  }
}

function showMessage(message, type) {
  // Simple alert for now - can be enhanced with toast notifications
  if (type === 'success') {
    alert('✓ ' + message);
  } else {
    alert('✗ ' + message);
  }
}

function createDefaultWorkflow() {
  // Create a default workflow on page load
  fetch('/workflows', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      name: 'Default Workflow',
      description: 'Auto-created workflow',
      workflowType: 'ingestion'
    })
  })
    .then(response => response.json())
    .then(workflow => {
      workflowId = workflow.id;
    })
    .catch(error => {
      console.log('Could not create default workflow:', error);
    });
}

// Window resize handler
window.addEventListener('resize', () => {
  drawConnections();
});
