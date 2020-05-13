import React, {CSSProperties, FC, useEffect, useState} from 'react';
import "./Paths.css";
import {StateProps, stateToProps} from "../../../src/store/appStore";
import {connect} from "react-redux";
import {RouteComponentProps} from "react-router";
import {Path} from "../../http/httpTypes";
import {delPath, getPaths} from "../../http/http";
import {Button, TextField, withStyles} from "@material-ui/core";
import GeneralServices from './../../services/GeneralServices.json'
import {MdDelete} from "react-icons/md";

interface IProps extends RouteComponentProps<any>, StateProps {

}

const ChipStyle: CSSProperties = {
    margin: '1.2vh 0.5vh',
    backgroundColor: 'white',
    color: '#3e8e41'
}

const Paths: FC<IProps> = (props) => {

    const [paths, setPaths] = useState<Path[]>([])
    const [search, setSearch] = useState<string>('')

    useEffect(() => {
        if (props.token !== '')
            getPaths(props.token, null, '', 'owner', props.idiom.idiom).then(
                response => {
                    setPaths(response.data.content)
                }
            )
    }, [props.token])

    const handleTextfield = (event: any) => {
        setSearch(event.target.value)
    }

    const handleSearch = () => {
        getPaths(props.token, 'title', search, 'owner', props.idiom.idiom).then(
            response => {
                setPaths(response.data.content)
            }
        )
    }
    const handleButton = (id:number)=>{
        props.history.push(GeneralServices.paths.map+"/"+id)
    }

    const createNew = () => {
        props.history.push(GeneralServices.paths.map)
    }


    const deletePath = (id:number) => {
        if(props.token !== '')
            delPath(props.token, id, props.idiom.idiom).then(
                response => {
                    getPaths(props.token, null, '', 'owner', props.idiom.idiom).then(
                        response => {
                            setPaths(response.data.content)
                        }
                    )

                },
                 err => {
                     console.log('erro')
                 }
            )

    }

    return (
        <div className="paths-wrapper">
            <p className='welcome-wrapper'>{props.idiom.paths.welcome}</p>
            <div className='paths-input-wrapper'>
                <TextField onChange={handleTextfield} className='textfield-input-wrapper' label={props.idiom.paths.search}/>
                <Button onClick={handleSearch} className='button-input-wrapper'>{props.idiom.paths.doSearch}</Button>
                <Button onClick={createNew} className='button-input-wrapper'>{props.idiom.paths.create}</Button>
            </div>
            {paths.map((p: Path) => (
                <div className='path-details-wrapper'>
                    <div className='path-flex-wrapper'>
                        <div className='first-line-wrapper'>
                            <span className='path-details-p'>{props.idiom.paths.title}</span>
                            <span className='path-details-p-text'>{p.title}</span>
                        </div>
                        <Button className='go-button-wrapper' onClick = {()=> handleButton(p.id)}>GOTO</Button>
                        <MdDelete className='del-button-wrapper' onClick = {()=> deletePath(p.id)}/>
                    </div>
                    <div className='details-wrapper'>
                        <span className='details-wrapper-title'>{props.idiom.paths.description}</span>
                        <span className='details-wrapper-text'>{p.description}</span>
                    </div>
                </div>
            ))}
        </div>
    );
}

export default connect(stateToProps)(Paths);
