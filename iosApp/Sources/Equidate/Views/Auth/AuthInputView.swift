//
//  AuthInputView.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-10-06.
//

import SwiftUI
import Shared
import Pow

struct AuthInputView: View {
    @Environment(\.dismiss) private var dismiss
    
    @State private var isLoading: KotlinBoolean
    @State private var errorMessage: String?
    
    private let viewModel: AuthViewModel
    private let mode: AuthMode
    private let onSuccess: () -> Void
    
    init(
        viewModel: AuthViewModel,
        mode: AuthMode,
        onSuccess: @escaping () -> Void
    ) {
        self.viewModel = viewModel
        self.mode = mode
        self.onSuccess = onSuccess
        self._isLoading = .init(initialValue: viewModel.isLoading.value)
        self._errorMessage = .init(initialValue: viewModel.errorMessage.value)
    }
    
    var body: some View {
        NavigationView {
            ZStack {
                LinearGradient(
                    colors: [Color(.systemBackground), Color(.secondarySystemBackground)],
                    startPoint: .topLeading,
                    endPoint: .bottomTrailing
                )
                .ignoresSafeArea()
                
                ScrollView(showsIndicators: false) {
                    VStack(spacing: 24) {
                        header
                        
                        VStack(spacing: 16) {
                            emailTextField
                            passwordTextField
                            if mode == .signUp {
                                confirmPasswordTextField
                            }
                            errorText
                            actionButton
                        }
                        .padding(20)
                        .background(.ultraThinMaterial, in: RoundedRectangle(cornerRadius: 20, style: .continuous))
                        .overlay(
                            RoundedRectangle(cornerRadius: 20, style: .continuous)
                                .strokeBorder(.separator.opacity(0.6))
                        )
                        .shadow(color: .black.opacity(0.06), radius: 20, x: 0, y: 12)
                        
                        footer
                    }
                    .padding(.horizontal, 20)
                    .padding(.vertical, 24)
                }
            }
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .principal) {
                    Text(mode == .signIn ? "Sign In" : "Create Account")
                        .font(.headline)
                        .accessibilityAddTraits(.isHeader)
                }
                ToolbarItem(placement: .navigationBarLeading) {
                    Button(action: { dismiss() }) {
                        Image(systemName: "xmark")
                    }
                    .accessibilityLabel("Close")
                }
            }
        }
        .collect(flow: viewModel.isLoading, into: $isLoading)
        .collect(flow: viewModel.errorMessage, into: $errorMessage)
    }
}

private extension AuthInputView {
    // MARK: - Sections
    var header: some View {
        VStack(spacing: 8) {
            Text("Welcome to Equidate")
                .font(.largeTitle).fontWeight(.bold)
                .multilineTextAlignment(.center)
                .minimumScaleFactor(0.85)
            Text(mode.description_)
                .font(.subheadline)
                .foregroundStyle(.secondary)
                .multilineTextAlignment(.center)
        }
        .frame(maxWidth: .infinity, alignment: .center)
        .padding(.top, 8)
    }
    
    var emailTextField: some View {
        HStack(spacing: 12) {
            Image(systemName: "envelope")
                .font(.body)
                .foregroundStyle(.secondary)
            TextField("Email", text: Binding(
                get: { viewModel.email.value },
                set: { viewModel.updateEmail(email: $0) }
            ))
            .textInputAutocapitalization(.never)
            .autocorrectionDisabled()
            .textContentType(.emailAddress)
            .keyboardType(.emailAddress)
        }
        .roundedField()
    }
    
    var passwordTextField: some View {
        HStack(spacing: 12) {
            Image(systemName: "lock")
                .font(.body)
                .foregroundStyle(.secondary)
            SecureField("Password", text: Binding(
                get: { viewModel.password.value },
                set: { viewModel.updatePassword(password: $0) }
            ))
            .textInputAutocapitalization(.never)
            .autocorrectionDisabled()
        }
        .roundedField()
    }
    
    var confirmPasswordTextField: some View {
        HStack(spacing: 12) {
            Image(systemName: "lock.rotation")
                .font(.body)
                .foregroundStyle(.secondary)
            SecureField("Confirm Password", text: Binding(
                get: { viewModel.confirmPassword.value },
                set: { viewModel.updateConfirmPassword(confirmPassword: $0) }
            ))
            .textInputAutocapitalization(.never)
            .autocorrectionDisabled()
        }
        .roundedField()
    }
    
    @ViewBuilder
    var errorText: some View {
        if let errorMessage {
            HStack(spacing: 8) {
                Image(systemName: "exclamationmark.triangle.fill")
                Text(errorMessage)
                    .font(.footnote)
            }
            .foregroundStyle(.red)
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.horizontal, 12)
            .padding(.vertical, 10)
            .background(Color.red.opacity(0.08), in: RoundedRectangle(cornerRadius: 12, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 12, style: .continuous)
                    .strokeBorder(Color.red.opacity(0.25))
            )
            .transition(.movingParts.glare)
            .animation(.spring(response: 0.5, dampingFraction: 0.8), value: errorMessage)
        }
    }
    
    @ViewBuilder
    var actionButton: some View {
        switch mode {
        case .signIn:
            Button(action: { viewModel.signIn(onAuthSuccess: onSuccess) }) {
                HStack {
                    if isLoading.boolValue { ProgressView().scaleEffect(0.9) }
                    Text("Log In")
                        .fontWeight(.semibold)
                }
                .frame(maxWidth: .infinity)
            }
            .buttonStyle(PrimaryCapsuleButtonStyle())
            .disabled(isLoading.boolValue)
            .opacity(isLoading.boolValue ? 0.8 : 1)
        case .signUp:
            Button(action: { viewModel.signUp(onAuthSuccess: onSuccess) }) {
                HStack {
                    if isLoading.boolValue { ProgressView().scaleEffect(0.9) }
                    Text("Create account")
                        .fontWeight(.semibold)
                }
                .frame(maxWidth: .infinity)
            }
            .buttonStyle(PrimaryCapsuleButtonStyle())
            .disabled(isLoading.boolValue)
            .opacity(isLoading.boolValue ? 0.8 : 1)
        }
    }
    
    var footer: some View {
        VStack(spacing: 6) {
            Text("By continuing, you agree to our Terms and Privacy Policy.")
                .font(.caption)
                .foregroundStyle(.secondary)
                .multilineTextAlignment(.center)
        }
        .frame(maxWidth: .infinity)
        .padding(.bottom, 8)
    }
}
