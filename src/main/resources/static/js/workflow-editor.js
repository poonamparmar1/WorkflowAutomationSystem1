// Workflow Editor JavaScript

let nodes = [];
let selectedNode = null;
let nodeCounter = 0;

// Initialize editor
document.addEventListener('DOMContentLoaded', function () {
  initializeDragAndDrop();
  loadExistingNodes();
  drawConnections();
});

// Initialize drag and drop
function initializeDragAndDrop() {
  const nodeItems = document.querySelectorAll('.node-item');
  const canvas = document.getElementById('nodesContainer');

  nodeItems.forEach(item => {
    item.addEventListener('dragstart', handleDragStart);
  });

  canvas.addEventListener('dragover', handleDragOver);
  canvas.addEventListener('drop', handleDrop);
}

function handleDragStart(e) {
  e.dataTransfer.effectAllowed = 'copy';
  e.dataTransfer.setData('nodeType', e.target.dataset.nodeType);
}

function handleDragOver(e) {
  e.preventDefault();
  e.dataTransfer.dropEffect = 'copy';
}

function handleDrop(e) {
  e.preventDefault();
  const nodeType = e.dataTransfer.getData('nodeType');
  const rect = e.currentTarget.getBoundingClientRect();
  const x = e.clientX - rect.left;
  const y = e.clientY - rect.top;

  addNodeToCanvas(nodeType, x, y);
}

// Add node to canvas
function addNodeToCanvas(nodeType, x, y, existingNode = null) {
  const node = existingNode || {
    id: null,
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
    'INPUT': 'Provide text or file',
    'STORE': 'Save content to KB',
    'RAG': 'Query KB for answers',
    'MEMORY': 'Remember conversation',
    'OUTPUT': 'Display final result'
  };
  return descriptions[nodeType] || '';
}

// Render node on canvas
function renderNode(node) {
  const container = document.getElementById('nodesContainer');
  const nodeElement = document.createElement('div');
  nodeElement.className = 'workflow-node';
  nodeElement.style.left = node.x + 'px';
  nodeElement.style.top = node.y + 'px';
  nodeElement.dataset.nodeId = node.position;

  nodeElement.innerHTML = `
        <div class="node-header">
            <i class="fas ${getNodeIcon(node.nodeType)} node-icon"></i>
            <button class="btn btn-sm btn-danger btn-node-action" onclick="deleteNode(${node.position})">
                <i class="fas fa-times"></i>
            </button>
        </div>
        <h6 class="node-title">${node.nodeLabel}</h6>
        <p class="node-description">${getNodeDescription(node.nodeType)}</p>
        <div class="connection-point input"></div>
        <div class="connection-point output"></div>
    `;

  // Make node draggable
  nodeElement.draggable = true;
  nodeElement.addEventListener('dragstart', (e) => {
    e.dataTransfer.effectAllowed = 'move';
    e.dataTransfer.setData('nodePosition', node.position);
    nodeElement.classList.add('dragging');
  });

  nodeElement.addEventListener('dragend', () => {
    nodeElement.classList.remove('dragging');
  });

  // Click to select
  nodeElement.addEventListener('click', () => {
    selectNode(node);
  });

  container.appendChild(nodeElement);

  // Hide instructions if nodes exist
  const instructions = document.querySelector('.canvas-instructions');
  if (instructions) {
    instructions.style.display = 'none';
  }
}

// Select node
function selectNode(node) {
  // Remove previous selection
  document.querySelectorAll('.workflow-node').forEach(el => {
    el.classList.remove('selected');
  });

  // Add selection to current node
  const nodeElement = document.querySelector(`[data-node-id="${node.position}"]`);
  if (nodeElement) {
    nodeElement.classList.add('selected');
  }

  selectedNode = node;
  showNodeConfiguration(node);
}

// Show node configuration
function showNodeConfiguration(node) {
  const configDiv = document.getElementById('nodeConfig');
  configDiv.innerHTML = `
        <div class="mb-3">
            <label class="form-label">Node Type</label>
            <input type="text" class="form-control" value="${node.nodeType}" readonly>
        </div>
        <div class="mb-3">
            <label class="form-label">Node Label</label>
            <input type="text" class="form-control" id="configNodeLabel" value="${node.nodeLabel}">
        </div>
        <div class="mb-3">
            <label class="form-label">Configuration (JSON)</label>
            <textarea class="form-control" id="configNodeConfig" rows="4">${node.configuration || ''}</textarea>
        </div>
        <button class="btn btn-primary btn-sm" onclick="updateNodeConfig()">
            <i class="fas fa-save"></i> Update
        </button>
    `;
}

// Update node configuration
function updateNodeConfig() {
  if (!selectedNode) return;

  selectedNode.nodeLabel = document.getElementById('configNodeLabel').value;
  selectedNode.configuration = document.getElementById('configNodeConfig').value;

  // Update node display
  const nodeElement = document.querySelector(`[data-node-id="${selectedNode.position}"]`);
  if (nodeElement) {
    nodeElement.querySelector('.node-title').textContent = selectedNode.nodeLabel;
  }

  showSuccess('Configuration updated', 'nodeConfig');
}

// Delete node
function deleteNode(position) {
  if (!confirm('Delete this node?')) return;

  nodes = nodes.filter(n => n.position !== position);

  // Remove from DOM
  const nodeElement = document.querySelector(`[data-node-id="${position}"]`);
  if (nodeElement) {
    nodeElement.remove();
  }

  drawConnections();

  // Show instructions if no nodes
  if (nodes.length === 0) {
    const instructions = document.querySelector('.canvas-instructions');
    if (instructions) {
      instructions.style.display = 'block';
    }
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

    const fromElement = document.querySelector(`[data-node-id="${fromNode.position}"]`);
    const toElement = document.querySelector(`[data-node-id="${toNode.position}"]`);

    if (fromElement && toElement) {
      const fromRect = fromElement.getBoundingClientRect();
      const toRect = toElement.getBoundingClientRect();
      const containerRect = document.getElementById('nodesContainer').getBoundingClientRect();

      const x1 = fromRect.right - containerRect.left;
      const y1 = fromRect.top + fromRect.height / 2 - containerRect.top;
      const x2 = toRect.left - containerRect.left;
      const y2 = toRect.top + toRect.height / 2 - containerRect.top;

      const path = document.createElementNS('http://www.w3.org/2000/svg', 'path');
      const d = `M ${x1} ${y1} C ${x1 + 50} ${y1}, ${x2 - 50} ${y2}, ${x2} ${y2}`;
      path.setAttribute('d', d);
      path.setAttribute('class', 'connection-line');
      svg.appendChild(path);
    }
  }
}

// Save workflow
function saveWorkflow() {
  const nodesToSave = nodes.map((node, index) => ({
    nodeType: node.nodeType,
    position: index,
    nodeLabel: node.nodeLabel,
    configuration: node.configuration
  }));

  // Save each node via API
  Promise.all(nodesToSave.map(node => {
    return fetch(`/workflows/${workflowId}/nodes`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(node)
    });
  }))
    .then(() => {
      alert('Workflow saved successfully!');
    })
    .catch(error => {
      alert('Error saving workflow: ' + error);
    });
}

// Run workflow
function runWorkflow() {
  const inputData = document.getElementById('executionInput').value;

  if (!inputData.trim()) {
    alert('Please enter some input data');
    return;
  }

  document.getElementById('executionResults').innerHTML = '<div class="spinner-border spinner-border-sm"></div> Running...';
  document.getElementById('statusList').innerHTML = '';

  fetch('/executions/run', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      workflowId: workflowId,
      inputData: inputData,
      sessionId: null
    })
  })
    .then(response => response.json())
    .then(data => {
      displayExecutionResult(data);
    })
    .catch(error => {
      document.getElementById('executionResults').innerHTML =
        `<div class="alert alert-danger">Error: ${error}</div>`;
    });
}

// Display execution result
function displayExecutionResult(execution) {
  const resultsDiv = document.getElementById('executionResults');
  const statusDiv = document.getElementById('statusList');

  resultsDiv.innerHTML = `
        <div class="alert alert-${execution.status === 'COMPLETED' ? 'success' : 'danger'}">
            <strong>Status:</strong> ${execution.status}
        </div>
        <div class="mb-2">
            <strong>Output:</strong>
            <pre class="mt-2">${execution.outputData || 'No output'}</pre>
        </div>
    `;

  // Show execution status for each node
  nodes.forEach((node, index) => {
    const li = document.createElement('li');
    li.textContent = `${index + 1}. ${node.nodeLabel}`;
    li.className = 'completed';
    statusDiv.appendChild(li);
  });
}

// Load existing nodes
function loadExistingNodes() {
  if (typeof existingNodes !== 'undefined' && existingNodes.length > 0) {
    existingNodes.forEach((node, index) => {
      addNodeToCanvas(
        node.nodeType,
        100 + (index * 220),
        150,
        {
          id: node.id,
          nodeType: node.nodeType,
          position: index,
          nodeLabel: node.nodeLabel || getNodeLabel(node.nodeType),
          configuration: node.configuration || '',
          x: 100 + (index * 220),
          y: 150
        }
      );
    });
  }
}

// Window resize handler
window.addEventListener('resize', () => {
  drawConnections();
});
