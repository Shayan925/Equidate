//
//  AuthView.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-10-06.
//

import SwiftUI
import Shared

struct AuthView: View {
    @State private var isLoggedIn: KotlinBoolean
    @State private var showSignIn = false
    @State private var showSignUp = false
    
    private let viewModel = injectAuthViewModel()
    
    init() {
        self._isLoggedIn = .init(initialValue: viewModel.isLoggedIn.value)
    }

    var body: some View {
        Group {
            if isLoggedIn.boolValue {
                ContentView()
            } else {
                LandingView(
                    onLogin: { showSignIn = true },
                    onGetStarted: { showSignUp = true }
                )
            }
        }
        .sheet(isPresented: $showSignIn) {
            AuthInputView(viewModel: viewModel, mode: .signIn) {
                showSignIn = false
            }
            .presentationDragIndicator(.visible)
        }
        .sheet(isPresented: $showSignUp) {
            AuthInputView(viewModel: viewModel, mode: .signUp) {
                showSignUp = false
            }
            .presentationDragIndicator(.visible)
        }
        .collect(flow: viewModel.isLoggedIn, into: $isLoggedIn)
    }
}

