//
//  SettingsView.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-09-20.
//

import Foundation
import SwiftUI
import UniformTypeIdentifiers
import Shared

struct SettingsView: View {
    private let authViewModel = injectAuthViewModel()
    private let notificationsManager = injectNotificationsManager()
    
    @State private var settingsViewModel: ViewModelBox<SettingsViewModel>
    @State private var isImporting: KotlinBoolean = false
    @State private var importResult: ImportResult? = nil
    @State private var showFilePicker = false
    @State private var showImportResult = false
    @State private var errorMessage: String? = nil
    
    init() {
        self._settingsViewModel = .init(initialValue: .init { injectSettingsViewModel() })
        self._isImporting = .init(initialValue: settingsViewModel.ref.isImporting.value)
        self._importResult = .init(initialValue: settingsViewModel.ref.importResult.value)
    }
    
    var body: some View {
        List {
            watchlistSection
            accountSection
            demoSection
        }
        .navigationTitle("Settings")
        .fileImporter(
            isPresented: $showFilePicker,
            allowedContentTypes: [.commaSeparatedText, .text],
            allowsMultipleSelection: false,
            onCompletion: handleFileImport
        )
        .collect(flow: settingsViewModel.ref.isImporting, into: $isImporting)
        .collect(flow: settingsViewModel.ref.importResult, into: $importResult)
        .onChange(of: importResult) { if $1 != nil { showImportResult = true } }
        .alert(alertTitle, isPresented: $showImportResult) {
            alertButtons
        } message: {
            Text(alertMessage)
        }
    }
}

private extension SettingsView {
    var watchlistSection: some View {
        Section("Watchlist") {
            Button {
                showFilePicker = true
            } label: {
                HStack {
                    Image(systemName: "square.and.arrow.up")
                    Text("Import Watchlist from CSV")
                }
            }
            .disabled(isImporting.boolValue)
        }
    }
    
    var accountSection: some View {
        Section("Account") {
            Button("Sign Out") {
                authViewModel.signOut()
            }
            .foregroundColor(.red)
        }
    }
    
    var demoSection: some View {
        Section("Demo") {
            Button("Notification") {
                notificationsManager._debugSchedulePushNotification(
                    id: "Demo",
                    title: "AAPL Q4 Report Today",
                    body: "Apple is set to release Q4 results on October 30, 2025."
                )
            }
            .foregroundStyle(.blue)
        }
    }
}

private extension SettingsView {
    func handleFileImport(_ result: Result<[URL], Error>) {
        switch result {
        case .success(let urls):
            guard let url = urls.first else { return }
            do {
                let csvContent = try String(contentsOf: url, encoding: .utf8)
                settingsViewModel.ref
                    .onAction(action: SettingsViewModel.ActionImportCSV(content: csvContent))
            } catch {
                errorMessage = "Error reading file: \(error.localizedDescription)"
                showImportResult = true
            }
            
        case .failure(let error):
            errorMessage = "Error selecting file: \(error.localizedDescription)"
            showImportResult = true
        }
    }
}

private extension SettingsView {
    var alertTitle: String {
        if let error = errorMessage { return "Error" }
        if importResult?.success == true { return "Import Successful" }
        return "Import Failed"
    }
    
    var alertMessage: String {
        errorMessage ?? importResult?.message ?? "Unknown error"
    }
    
    @ViewBuilder
    var alertButtons: some View {
        Button("OK") {
            showImportResult = false
            settingsViewModel.ref.onAction(
                action: SettingsViewModel.ActionClearImport()
            )
            errorMessage = nil
            importResult = nil
        }
    }
}
