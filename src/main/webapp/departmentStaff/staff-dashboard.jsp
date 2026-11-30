<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Worker Dashboard</title>
<script src="https://cdn.tailwindcss.com"></script>
</head>
<body class="bg-gray-100">

	<!-- Navbar -->
	<div class="flex justify-between items-center p-4 bg-white shadow">
		<h1 class="text-xl font-bold text-blue-700">CivicIssueReporter</h1>
		<div class="flex gap-4">
			<button class="px-3 py-1 bg-blue-600 text-white rounded-lg">Dashboard</button>
			<button class="px-3 py-1 bg-red-500 text-white rounded-lg">Logout</button>
		</div>
	</div>

	<!-- Main Content -->
	<div class="p-6">
		<h2 class="text-2xl font-bold mb-4 text-gray-800">Worker
			Dashboard</h2>
		<p class="text-gray-600 mb-6">View assigned issues and update
			their status</p>

		<!-- Stats -->
		<div class="grid grid-cols-3 gap-4 mb-6">
			<div class="bg-white p-4 rounded-lg shadow">
				<h3 class="text-gray-600">Assigned</h3>
				<p class="text-2xl font-bold text-blue-600">3</p>
			</div>
			<div class="bg-white p-4 rounded-lg shadow">
				<h3 class="text-gray-600">In Progress</h3>
				<p class="text-2xl font-bold text-yellow-500">1</p>
			</div>
			<div class="bg-white p-4 rounded-lg shadow">
				<h3 class="text-gray-600">Completed</h3>
				<p class="text-2xl font-bold text-green-600">2</p>
			</div>
		</div>

		<!-- Assigned Issues -->
		<div class="bg-white rounded-lg shadow p-4">
			<h3 class="text-lg font-semibold mb-3">My Assigned Issues</h3>
			<table class="w-full border-collapse">
				<thead>
					<tr class="bg-gray-200 text-left">
						<th class="p-2">Title</th>
						<th class="p-2">Location</th>
						<th class="p-2">Current Status</th>
						<th class="p-2">Update Status</th>
					</tr>
				</thead>
				<tbody>
					<tr class="border-b">
						<td class="p-2">Broken Pipeline</td>
						<td class="p-2">Ekvira Nagar, Amravati</td>
						<td class="p-2 text-yellow-500">In Progress</td>
						<td class="p-2"><select class="border rounded p-1">
								<option>In Progress</option>
								<option>Completed</option>
						</select>
							<button class="bg-green-500 text-white px-3 py-1 rounded ml-2">Update</button>
						</td>
					</tr>
					<tr class="border-b">
						<td class="p-2">Garbage Littered</td>
						<td class="p-2">Sai Nagar, Amravati</td>
						<td class="p-2 text-green-600">Completed</td>
						<td class="p-2">
							<button class="bg-gray-400 text-white px-3 py-1 rounded">Done</button>
						</td>
					</tr>
				</tbody>
			</table>
		</div>
	</div>
</body>
</html>