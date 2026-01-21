package com.example.controller;

import com.example.DTOs.BlockDTO;
import com.example.service.BlockService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/blocks")
public class BlockController {
    private final BlockService blockService;
    public BlockController(BlockService blockService){
        this.blockService = blockService;
    }

    @PostMapping
    public ResponseEntity<BlockDTO> createBlock(@RequestBody BlockDTO blockDTO){
        BlockDTO createdBlock = blockService.createBlock(blockDTO);
        return new ResponseEntity<>(createdBlock, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<BlockDTO>> getAllBlocks(){
        List<BlockDTO> blocks = blockService.getAllBlocks();
        return new ResponseEntity<>(blocks, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BlockDTO> getBlockById(@PathVariable Long id){
        BlockDTO block = blockService.getBlockById(id);
        if(block != null){
            return new ResponseEntity<>(block,HttpStatus.OK);
        }else{
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<BlockDTO> updateBlock(@PathVariable Long id, @RequestBody BlockDTO blockDTO){
        BlockDTO updatedBLock = blockService.updateBlock(id, blockDTO);
        if(updatedBLock != null){
            return new ResponseEntity<>(updatedBLock, HttpStatus.OK);
        }else{
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBlock(@PathVariable Long id){
          blockService.deleteBlock(id);
          return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
