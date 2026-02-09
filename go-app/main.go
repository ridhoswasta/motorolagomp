package main

import (
	"embed"
	"encoding/json"
	"io"
	"log"
	"mime"
	"net/http"
	"path"
	"strings"
	"time"
)

//go:embed web
var webAssets embed.FS

type actionRequest struct {
	Action string `json:"action"`
	ID     string `json:"id"`
}

type actionResponse struct {
	Status  string `json:"status"`
	Message string `json:"message"`
}

func main() {
	mux := http.NewServeMux()
	mux.HandleFunc("/", indexHandler)
	mux.HandleFunc("/api/action", actionHandler)
	mux.HandleFunc("/api/health", healthHandler)
	mux.Handle("/static/", http.StripPrefix("/static/", http.HandlerFunc(staticHandler)))

	server := &http.Server{
		Addr:              ":8080",
		Handler:           mux,
		ReadHeaderTimeout: 5 * time.Second,
	}

	log.Println("MotoTRBO XCMP Go UI listening on http://localhost:8080")
	log.Fatal(server.ListenAndServe())
}

func indexHandler(w http.ResponseWriter, r *http.Request) {
	if r.URL.Path != "/" {
		http.NotFound(w, r)
		return
	}
	data, err := webAssets.ReadFile("web/index.html")
	if err != nil {
		http.Error(w, "index not found", http.StatusInternalServerError)
		return
	}
	w.Header().Set("Content-Type", "text/html; charset=utf-8")
	_, _ = w.Write(data)
}

func staticHandler(w http.ResponseWriter, r *http.Request) {
	cleanPath := path.Clean(strings.TrimPrefix(r.URL.Path, "/"))
	assetPath := path.Join("web", cleanPath)
	data, err := webAssets.ReadFile(assetPath)
	if err != nil {
		http.NotFound(w, r)
		return
	}
	contentType := mime.TypeByExtension(path.Ext(assetPath))
	if contentType == "" {
		contentType = "application/octet-stream"
	}
	w.Header().Set("Content-Type", contentType)
	_, _ = w.Write(data)
}

func actionHandler(w http.ResponseWriter, r *http.Request) {
	if r.Method != http.MethodPost {
		w.Header().Set("Allow", http.MethodPost)
		http.Error(w, "method not allowed", http.StatusMethodNotAllowed)
		return
	}

	body, err := io.ReadAll(r.Body)
	if err != nil {
		http.Error(w, "failed to read request", http.StatusBadRequest)
		return
	}

	var req actionRequest
	if err := json.Unmarshal(body, &req); err != nil {
		http.Error(w, "invalid payload", http.StatusBadRequest)
		return
	}
	req.Action = strings.TrimSpace(req.Action)
	if req.Action == "" {
		http.Error(w, "action required", http.StatusBadRequest)
		return
	}
	log.Printf("action=%s id=%s", req.Action, req.ID)

	message := "Queued " + req.Action
	if strings.TrimSpace(req.ID) != "" {
		message += " for ID " + strings.TrimSpace(req.ID)
	}

	resp := actionResponse{Status: "ok", Message: message}
	payload, err := json.Marshal(resp)
	if err != nil {
		http.Error(w, "failed to encode response", http.StatusInternalServerError)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	_, _ = w.Write(payload)
}

func healthHandler(w http.ResponseWriter, r *http.Request) {
	w.Header().Set("Content-Type", "application/json")
	_, _ = w.Write([]byte(`{"status":"ok"}`))
}
