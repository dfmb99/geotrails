import React, {FC, useEffect, useState} from 'react';
import {IdiomProps, idiomToProps} from "../../../store/appStore";
import {connect} from "react-redux";
import {RouteComponentProps} from "react-router";
import './Types.css'
import {docs} from "../../../http/http";

interface IProps extends RouteComponentProps<any>, IdiomProps {

}

interface Type {
    name: string
    comment: string
    params: Parameter[]
}

interface Parameter {
    name: string
    type: string
    required: boolean
    comment: string
}

const Types: FC<IProps> = (props) => {

    const [types, setTypes] = useState<Type[] | undefined>(undefined)

    useEffect(() => {
        docs('Types').then(
            response => {
                setTypes(JSON.parse(response.data))
            }
        )
    })

    return (
        <div className='types-super'>
            {types !== undefined ?
                <>
                    {types.map((t) => (
                        <div className='types-wrapper'>
                            <span style={{fontWeight: 'bold'}}>{props.idiom.types.name + t.name}</span>
                            <br/>
                            <span>{t.comment}</span>
                            {t.params.map((p) => (
                                <li className='li-wrapper'>
                                    {p.required ? props.idiom.types.required : props.idiom.types.optional}
                                    {' - ' + p.type + ' ' + p.name + ' ' + p.comment}
                                </li>
                            ))}
                            <div style={{height: '4px', backgroundColor: 'black'}}/>
                        </div>
                    ))}
                </>
                : null}
        </div>
    )
}

export default connect(idiomToProps)(Types)
